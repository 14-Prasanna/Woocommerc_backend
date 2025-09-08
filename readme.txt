Fetchto WooCommerce Plugin

Overview

The Fetchto WooCommerce Plugin seamlessly integrates your WooCommerce store with the Fetchto order management system. This plugin enables secure order transmission using AES-GCM-256 encryption and HMAC-SHA256 for data integrity, automatic AWB generation for supported couriers (e.g., DTDC), order tracking, and email notifications for order updates. It provides an admin dashboard for managing orders and a public-facing interface for customers to view tracking details.

Features





Secure Order Transmission: Encrypts and sends order data to the Fetchto API.



Automatic AWB Generation: Automatically generates AWBs for couriers like DTDC.



Order Tracking: Displays tracking details in the WooCommerce admin and customer views.



Email Notifications: Sends updates to customers with AWB, status, courier name, and order details.



Customizable Settings: Configure Seller ID, Secret Key, HMAC Key, and tracking URL via the admin panel.



Webhook Support: Handles encrypted webhook updates for real-time order status changes.

Installation





Download the Plugin: Obtain the plugin ZIP file from the Fetchto Seller Portal or repository.



Upload to WordPress:





Log in to your WordPress admin panel.



Navigate to Plugins > Add New > Upload Plugin.



Select the plugin ZIP file and click Install Now.



Activate the Plugin: Click Activate Plugin after installation.



Configure Settings: Go to Settings > Fetchto in the WordPress admin menu to set up your credentials.

Configuration

Seller Registration





Visit the Fetchto Seller Portal (seller.fetchto.com).



Register with your company name, email, and company registration URL.



Receive your Seller ID, Secret Key, and HMAC Key upon registration.



Store these credentials securely.

Plugin Setup





In the WordPress admin, navigate to Settings > Fetchto.



Enter your Seller ID, Secret Key, HMAC Key, and Tracking Base URL.



Choose the Shipping Details Placement (e.g., My Account pages or custom pages).



Save the settings to enable API communication and tracking.



(Optional) Use the Reset Fetchto Settings button to clear credentials if needed.

Webhook Configuration





Ensure your backend sends encrypted POST requests to the webhook endpoint: http://your-site.com/wp-json/fetchto/v1/update-awb.



The payload should include sellerId, wooOrderId, courierName, AWB, and status.



The plugin will decrypt and update order meta data accordingly.

Usage

Creating an Order





When a new order is placed, the plugin encrypts the order data and sends it to the Fetchto API via the woocommerce_new_order hook.



The Fetchto system processes the order and may generate an AWB.

Updating Courier and AWB





In the WooCommerce admin, view order details under Fetchto Details to see or update courier information.



For supported couriers (e.g., DTDC), an AWB is auto-generated upon update.



Customers receive email notifications with updated tracking details.

Tracking Orders





Admins can view tracking details (Courier Name, Status, AWB) in the order edit screen.



Customers see tracking details on the order confirmation page or My Account area (based on placement settings).



A footer link to the tracking URL is added for easy access.

