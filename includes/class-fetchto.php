<?php
/**
 * The core plugin class.
 */

class Fetchto {
    protected $loader;
    protected $plugin_name;
    protected $version;

    public function __construct() {
        $this->plugin_name = 'fetchto';
        $this->version = FETCHTO_VERSION;
        $this->load_dependencies();
        $this->set_locale();
        $this->define_admin_hooks();
        $this->define_public_hooks();
        $this->define_webhook_hooks();
        $this->define_order_hooks();
    }

    private function load_dependencies() {
        $this->loader = new Fetchto_Loader();
    }

    private function set_locale() {
        $plugin_i18n = new Fetchto_i18n();
        $this->loader->add_action('plugins_loaded', $plugin_i18n, 'load_plugin_textdomain');
    }

    private function define_admin_hooks() {
        $plugin_admin = new Fetchto_Admin($this->get_plugin_name(), $this->get_version());
        $this->loader->add_action('admin_enqueue_scripts', $plugin_admin, 'enqueue_styles');
        $this->loader->add_action('admin_enqueue_scripts', $plugin_admin, 'enqueue_scripts');
        $this->loader->add_action('admin_menu', $plugin_admin, 'add_settings_page');
        $this->loader->add_action('admin_init', $plugin_admin, 'register_settings');
        $this->loader->add_action('admin_post_fetchto_reset_settings', $plugin_admin, 'handle_reset');
        $this->loader->add_action('woocommerce_admin_order_data_after_order_details', $plugin_admin, 'display_order_meta_in_admin');
    }

    private function define_public_hooks() {
        $plugin_public = new Fetchto_Public($this->get_plugin_name(), $this->get_version());
        $this->loader->add_action('wp_enqueue_scripts', $plugin_public, 'enqueue_styles');
        $this->loader->add_action('wp_enqueue_scripts', $plugin_public, 'enqueue_scripts');
        $this->loader->add_action('woocommerce_order_details_after_order_table', $plugin_public, 'display_order_details');
        $this->loader->add_action('wp_footer', $plugin_public, 'add_footer_link');
    }

    private function define_webhook_hooks() {
        $plugin_webhook = new Fetchto_Webhook();
        $this->loader->add_action('rest_api_init', $plugin_webhook, 'register_webhook_endpoint');
    }

    private function define_order_hooks() {
        $this->loader->add_action('woocommerce_new_order', $this, 'send_encrypted_order', 10, 1);
    }

    public function send_encrypted_order($order_id) {
    $order = wc_get_order($order_id);
    if (!$order) {
        return;
    }

    $settings = get_option('fetchto_settings', []);
    $seller_id = $settings['seller_id'] ?? '';
    $secret_key = $settings['secret_key'] ?? '';
    $hmac_key = $settings['hmac_key'] ?? '';
    $webhook_url = rest_url(FETCHTO_WEBHOOK_ENDPOINT); // e.g., http://localhost:10010/wp-json/fetchto/v1/update-awb

    if (empty($seller_id) || empty($secret_key) || empty($hmac_key)) {
        error_log('Fetchto: Missing settings for order ' . $order_id);
        return;
    }

    // Build payload matching DecryptedOrderRequest.
    $products = [];
    foreach ($order->get_items() as $item) {
        $product = $item->get_product();
        $products[] = [
            'product_id' => (string) $item->get_product_id(),
            'skuId' => $product ? $product->get_sku() : '',
            'category' => implode(', ', wp_get_object_terms($item->get_product_id(), 'product_cat', ['fields' => 'names'])),
            'quantity' => $item->get_quantity(),
            'price' => (double) $item->get_total(),
            'name' => $item->get_name(),
        ];
    }

    $shipping_address = $order->get_formatted_shipping_address();
    $payload = [
        'products' => $products,
        'totalPrice' => (double) $order->get_total(),
        'shippingAddress' => $shipping_address,
        'phoneNumber' => $order->get_billing_phone(),
        'buyerName' => $order->get_formatted_billing_full_name(),
        'buyerEmail' => $order->get_billing_email(),
        'wooOrderId' => (string) $order_id,
        'weight' => (double) $order->get_meta('_shipping_weight', true) ?: 0.0,
        'pincode' => $order->get_shipping_postcode(),
        'nearbyLocation' => $order->get_shipping_city(),
        'parcel_type' => 'standard',
        'webhookUrl' => $webhook_url,
    ];

    $json = json_encode($payload);
    if (!$json) {
        error_log('Fetchto: JSON encode failed for order ' . $order_id);
        return;
    }

    $encryption = new Fetchto_Encryption();
    try {
        $encrypted = $encryption->encrypt($json, $secret_key, $hmac_key);
        $response = wp_remote_post(FETCHTO_BACKEND_URL . "/api/orders/{$seller_id}", [ // Updated endpoint
            'body' => json_encode($encrypted),
            'headers' => ['Content-Type' => 'application/json'],
        ]);

        if (is_wp_error($response)) {
            error_log('Fetchto: API error for order ' . $order_id . ': ' . $response->get_error_message());
        }
    } catch (Exception $e) {
        error_log('Fetchto: Encryption error for order ' . $order_id . ': ' . $e->getMessage());
    }
}

    public function get_plugin_name() {
        return $this->plugin_name;
    }

    public function get_version() {
        return $this->version;
    }

    public function run() {
        $this->loader->run();
    }
}