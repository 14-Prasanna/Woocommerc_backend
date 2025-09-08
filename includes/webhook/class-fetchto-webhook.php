<?php
/**
 * Webhook handler for incoming encrypted payloads.
 */
class Fetchto_Webhook {
    public function register_webhook_endpoint() {
        register_rest_route('fetchto/v1', '/update-awb', [
            'methods' => 'POST',
            'callback' => [$this, 'handle_webhook'],
            'permission_callback' => '__return_true', // Open for backend; secure via HMAC.
        ]);
    }
    public function handle_webhook(WP_REST_Request $request) {
        $body = $request->get_json_params();
        if (!isset($body['iv']) || !isset($body['ciphertext']) || !isset($body['hmacSignature'])) {
            return new WP_REST_Response(['error' => 'Invalid payload'], 400);
        }
        $settings = get_option('fetchto_settings', []);
        $secret_key = $settings['secret_key'] ?? '';
        $hmac_key = $settings['hmac_key'] ?? '';
        if (empty($secret_key) || empty($hmac_key)) {
            return new WP_REST_Response(['error' => 'Missing keys'], 500);
        }
        $encryption = new Fetchto_Encryption();
        try {
            $decrypted = $encryption->decrypt(
                $body['iv'],
                $body['ciphertext'],
                $body['hmacSignature'],
                $secret_key,
                $hmac_key
            );
            $payload = json_decode($decrypted, true);
            if (!$payload || !isset($payload['wooOrderId'])) {
                throw new Exception('Invalid decrypted payload');
            }
            $order_id = $payload['wooOrderId'];
            $order = wc_get_order($order_id);
            if (!$order) {
                throw new Exception('Order not found');
            }
            // Update meta data
            update_post_meta($order_id, '_courier_name', sanitize_text_field($payload['courierName'] ?? ''));
            update_post_meta($order_id, '_status', sanitize_text_field($payload['status'] ?? ''));
            update_post_meta($order_id, '_awb', sanitize_text_field($payload['AWB'] ?? ''));
            // Update WooCommerce order status if tracking status is "Delivered"
            if (strtolower($payload['status'] ?? '') === 'delivered') {
                $order->update_status('completed'); // Use 'completed' for "Delivered" in WooCommerce
            }
            return new WP_REST_Response(['success' => true], 200);
        } catch (Exception $e) {
            error_log('Fetchto Webhook Error: ' . $e->getMessage());
            return new WP_REST_Response(['error' => $e->getMessage()], 400);
        }
    }
}