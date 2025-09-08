# Fetchto WooCommerce Plugin

## Overview

The Fetchto WooCommerce Plugin integrates your WooCommerce store with the Fetchto order management system. It enables secure order transmission using AES-GCM-256 encryption and HMAC-SHA256 for data integrity, automatic AWB generation for supported couriers (e.g., DTDC), order tracking, and email notifications for order updates.

---

## Features

- **Secure Order Transmission**: Encrypts order data and sends it to the Fetchto API.  
- **Automatic AWB Generation**: Generates AWB for couriers like DTDC.  
- **Order Tracking**: Displays order status and tracking details in the WooCommerce dashboard.  
- **Email Notifications**: Sends updates to customers with AWB, status, courier name, and order details.  
- **Seller Dashboard**: Allows sellers to manage orders and select couriers.

---

## Installation

1. **Download the Plugin**  
   Obtain the plugin ZIP file from the Fetchto Seller Portal.

2. **Upload to WordPress**  
   - Log in to your WordPress admin panel.  
   - Navigate to `Plugins` > `Add New` > `Upload Plugin`.  
   - Select the plugin ZIP file and click **Install Now**.

3. **Activate the Plugin**  
   Click **Activate Plugin** after installation.

4. **Configure Settings**  
   Go to `WooCommerce` > `Settings` > `Fetchto Integration` to enter your credentials.

---

## Configuration

### Seller Registration

- Visit the [Fetchto Seller Portal](https://seller.fetchto.com).  
- Register with your company name, email, and company registration URL.  
- Receive your **Seller ID**, **Secret Key**, and **HMAC Key** upon registration.  
- Store these credentials securely.

### Plugin Setup

- In WordPress, navigate to `WooCommerce` > `Settings` > `Fetchto Integration`.  
- Enter your **Seller ID**, **Secret Key**, and **HMAC Key**.  
- (Optional) Set a custom Webhook URL (defaults to `http://localhost:10010/wp-json/fetchto/v1/update-awb`).  
- Save the settings.

---

## Usage

### Creating an Order

- When a customer places an order, the plugin encrypts the order data and sends it to the Fetchto API.  
- The system creates an order and AWB, updating the status in WooCommerce.

### Updating Courier and AWB

- In the Fetchto Dashboard (`WooCommerce` > `Fetchto Orders`), select a courier (e.g., DTDC).  
- For DTDC, an AWB is auto-generated; for others, enter the tracking number manually.  
- Customers receive email updates with AWB, status, and courier details.

### Tracking Orders

- View orders and statuses in the Fetchto Dashboard.  
- Customers can track orders using the tracking URL in email notifications.

---

## Sample PHP Code

```php
/*
Plugin Name: Fetchto WooCommerce Integration
Description: Integrates WooCommerce with Fetchto for order management.
Version: 1.0.0
Author: Fetchto Development Team
*/

if (!defined('ABSPATH')) {
    exit;
}

class Fetchto_WooCommerce_Integration {
    private $seller_id;
    private $secret_key;
    private $hmac_key;
    private $api_url = 'http://localhost:8082/api/orders/';

    public function __construct() {
        $this->seller_id = get_option('fetchto_seller_id');
        $this->secret_key = get_option('fetchto_secret_key');
        $this->hmac_key = get_option('fetchto_hmac_key');
        add_action('woocommerce_order_status_processing', [$this, 'send_order']);
        add_action('rest_api_init', [$this, 'register_webhook']);
    }

    public function register_webhook() {
        register_rest_route('fetchto/v1', '/update-awb', [
            'methods' => 'POST',
            'callback' => [$this, 'handle_webhook'],
            'permission_callback' => '__return_true',
        ]);
    }

    public function send_order($order_id) {
        $order = wc_get_order($order_id);
        $order_data = [
            'wooOrderId' => (string)$order_id,
            'products' => array_map(function($item) {
                $product = $item->get_product();
                return [
                    'name' => $product->get_name(),
                    'quantity' => $item->get_quantity(),
                    'price' => $item->get_total()
                ];
            }, $order->get_items()),
            'totalPrice' => $order->get_total(),
            'shippingAddress' => $order->get_formatted_shipping_address(),
            'phoneNumber' => $order->get_billing_phone(),
            'buyerName' => $order->get_billing_first_name() . ' ' . $order->get_billing_last_name(),
            'buyerEmail' => $order->get_billing_email(),
            'pincode' => $order->get_shipping_postcode(),
            'nearbyLocation' => get_post_meta($order_id, 'nearby_location', true) ?: '',
            'weight' => get_post_meta($order_id, 'weight', true) ?: 1.0,
            'parcel_type' => get_post_meta($order_id, 'parcel_type', true) ?: 'STANDARD'
        ];

        $iv = openssl_random_pseudo_bytes(12);
        $ciphertext = openssl_encrypt(
            json_encode($order_data),
            'aes-256-gcm',
            base64_decode($this->secret_key),
            OPENSSL_RAW_DATA,
            $iv,
            $tag
        );

        $iv_base64 = base64_encode($iv);
        $combined = $ciphertext . $tag;
        $ciphertext_base64 = base64_encode($combined);
        $hmac = hash_hmac('sha256', $iv_base64 . $ciphertext_base64, base64_decode($this->hmac_key), true);
        $hmac_base64 = base64_encode($hmac);

        $response = wp_remote_post($this->api_url . $this->seller_id, [
            'body' => json_encode([
                'iv' => $iv_base64,
                'ciphertext' => $ciphertext_base64,
                'hmacSignature' => $hmac_base64
            ]),
            'headers' => ['Content-Type' => 'application/json'],
            'timeout' => 30
        ]);

        if (is_wp_error($response)) {
            error_log('Fetchto API error: ' . $response->get_error_message());
        } else {
            update_post_meta($order_id, 'fetchto_status', 'sent');
        }
    }

    public function handle_webhook($request) {
        $data = $request->get_json_params();
        $iv = base64_decode($data['iv']);
        $ciphertext_with_tag = base64_decode($data['ciphertext']);
        $received_hmac = base64_decode($data['hmacSignature']);

        $calculated_hmac = hash_hmac('sha256', $data['iv'] . $data['ciphertext'], base64_decode($this->hmac_key), true);
        if (!hash_equals($calculated_hmac, $received_hmac)) {
            return new WP_Error('invalid_hmac', 'HMAC verification failed', ['status' => 403]);
        }

        $decrypted = openssl_decrypt(
            $ciphertext_with_tag,
            'aes-256-gcm',
            base64_decode($this->secret_key),
            OPENSSL_RAW_DATA,
            $iv,
            substr($ciphertext_with_tag, -16)
        );

        if ($decrypted === false) {
            return new WP_Error('decryption_failed', 'Decryption failed', ['status' => 400]);
        }

        $payload = json_decode($decrypted, true);
        $order_id = $payload['wooOrderId'];
        update_post_meta($order_id, 'fetchto_status', $payload['status']);
        update_post_meta($order_id, 'courier_name', $payload['courierName']);
        update_post_meta($order_id, 'tracking_number', $payload['AWB']);
        update_post_meta($order_id, 'seller_id', $payload['sellerId']);

        $this->send_email_notification($order_id, $payload);
        return rest_ensure_response(['status' => 'success']);
    }

    private function send_email_notification($order_id, $payload) {
        $order = wc_get_order($order_id);
        $to = $order->get_billing_email();
        $subject = 'Order Update: ' . $order_id;
        $message = "Dear {$order->get_billing_first_name()},\n\n";
        $message .= "Your order (ID: {$order_id}) has been updated:\n";
        $message .= "- Status: {$payload['status']}\n";
        $message .= "- Courier: {$payload['courierName']}\n";
        $message .= "- Tracking Number: {$payload['AWB']}\n";
        $message .= "- Seller ID: {$payload['sellerId']}\n";
        $message .= "\nTrack your order at: https://track.fetchto.com";
        $headers = ['Content-Type: text/plain; charset=UTF-8'];
        wp_mail($to, $subject, $message, $headers);
    }
}
```
Troubleshooting

API Errors: Verify the API URL (http://localhost:8082) and Seller ID.

Encryption Issues: Ensure Secret Key and HMAC Key are correct.

Webhook Failures: Confirm the webhook URL is accessible.

Email Issues: Check WordPress email settings (consider using an SMTP plugin).

Support

Contact Fetchto support at:

Email: support@fetchto.com

Website: https://fetchto.com/support


This format ensures your content is structured professionally with proper Markdown syntax, making it ideal

new Fetchto_WooCommerce_Integration();
