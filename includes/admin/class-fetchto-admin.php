<?php
/**
 * The admin-specific functionality of the plugin.
 */

class Fetchto_Admin {
    private $plugin_name;
    private $version;

    public function __construct($plugin_name, $version) {
        $this->plugin_name = $plugin_name;
        $this->version = $version;
    }

    public function enqueue_styles() {
        wp_enqueue_style($this->plugin_name . '-admin', FETCHTO_PLUGIN_URL . 'includes/admin/css/fetchto-admin.css', [], $this->version, 'all');
    }

    public function enqueue_scripts() {
        wp_enqueue_script($this->plugin_name . '-admin', FETCHTO_PLUGIN_URL . 'includes/admin/js/fetchto-admin.js', ['jquery'], $this->version, true);
    }

    public function add_settings_page() {
        add_options_page(
            __('Fetchto Settings', 'fetchto'),
            __('Fetchto', 'fetchto'),
            'manage_options',
            'fetchto',
            [$this, 'settings_page']
        );
    }

    public function register_settings() {
        register_setting('fetchto_group', 'fetchto_settings');

        add_settings_section(
            'fetchto_main_section',
            __('Main Settings', 'fetchto'),
            null,
            'fetchto'
        );

        add_settings_field(
            'seller_id',
            __('Seller ID', 'fetchto'),
            [$this, 'seller_id_callback'],
            'fetchto',
            'fetchto_main_section'
        );

        add_settings_field(
            'secret_key',
            __('Secret Key', 'fetchto'),
            [$this, 'secret_key_callback'],
            'fetchto',
            'fetchto_main_section'
        );

        add_settings_field(
            'hmac_key',
            __('HMAC Key', 'fetchto'),
            [$this, 'hmac_key_callback'],
            'fetchto',
            'fetchto_main_section'
        );

        add_settings_field(
            'tracking_base_url',
            __('Tracking Base URL', 'fetchto'),
            [$this, 'tracking_base_url_callback'],
            'fetchto',
            'fetchto_main_section'
        );

        add_settings_field(
            'shipping_details_placement',
            __('Shipping Details Placement', 'fetchto'),
            [$this, 'shipping_details_placement_callback'],
            'fetchto',
            'fetchto_main_section'
        );
    }

    public function settings_page() {
        require_once FETCHTO_PLUGIN_DIR . 'includes/admin/partials/fetchto-admin-display.php';
    }

    public function seller_id_callback() {
        $settings = get_option('fetchto_settings', []);
        printf(
            '<input type="text" id="seller_id" name="fetchto_settings[seller_id]" value="%s" />',
            isset($settings['seller_id']) ? esc_attr($settings['seller_id']) : ''
        );
    }

    public function secret_key_callback() {
        $settings = get_option('fetchto_settings', []);
        printf(
            '<input type="text" id="secret_key" name="fetchto_settings[secret_key]" value="%s" size="50" />',
            isset($settings['secret_key']) ? esc_attr($settings['secret_key']) : ''
        );
    }

    public function hmac_key_callback() {
        $settings = get_option('fetchto_settings', []);
        printf(
            '<input type="text" id="hmac_key" name="fetchto_settings[hmac_key]" value="%s" size="50" />',
            isset($settings['hmac_key']) ? esc_attr($settings['hmac_key']) : ''
        );
    }

    public function tracking_base_url_callback() {
        $settings = get_option('fetchto_settings', []);
        printf(
            '<input type="text" id="tracking_base_url" name="fetchto_settings[tracking_base_url]" value="%s" size="50" />',
            isset($settings['tracking_base_url']) ? esc_attr($settings['tracking_base_url']) : 'http://localhost:5174'
        );
        echo '<p class="description">' . __('Enter the base URL for tracking (e.g., http://tracking.example.com/).', 'fetchto') . '</p>';
    }

    public function shipping_details_placement_callback() {
        $settings = get_option('fetchto_settings', []);
        $selected = isset($settings['shipping_details_placement']) ? $settings['shipping_details_placement'] : '';

        // Fetch all pages (WP pages, including WooCommerce pages like Shop, Cart, My Account endpoints).
        $pages = get_pages(['sort_column' => 'post_title']);
        $woocommerce_pages = wc_get_page_id('myaccount'); // Example, fetch My Account page.
        // For simplicity, list all pages and add Woo endpoints as custom options.
        echo '<select id="shipping_details_placement" name="fetchto_settings[shipping_details_placement]">';
        echo '<option value="">' . __('Select placement', 'fetchto') . '</option>';
        echo '<option value="my-account-view-order"' . selected($selected, 'my-account-view-order', false) . '>' . __('My Account - View Order', 'fetchto') . '</option>';
        // Add more Woo endpoints if needed, e.g., Dashboard, Orders, Addresses.
        echo '<option value="my-account-dashboard"' . selected($selected, 'my-account-dashboard', false) . '>' . __('My Account - Dashboard', 'fetchto') . '</option>';
        echo '<option value="my-account-orders"' . selected($selected, 'my-account-orders', false) . '>' . __('My Account - Orders', 'fetchto') . '</option>';
        echo '<option value="my-account-addresses"' . selected($selected, 'my-account-addresses', false) . '>' . __('My Account - Addresses', 'fetchto') . '</option>';
        // Fetch dynamic pages from theme/Woo.
        foreach ($pages as $page) {
            echo '<option value="' . esc_attr($page->ID) . '"' . selected($selected, $page->ID, false) . '>' . esc_html($page->post_title) . '</option>';
        }
        echo '</select>';
        echo '<p class="description">' . __('The plugin dynamically scans WooCommerce and your theme for available pages and endpoints (like Dashboard, Orders, Addresses). Use the shortcode [fetchto_tracking] on custom pages if needed.', 'fetchto') . '</p>';
    }

    public function handle_reset() {
        check_admin_referer('fetchto_reset');
        $settings = get_option('fetchto_settings', []);
        unset($settings['seller_id'], $settings['secret_key'], $settings['hmac_key']);
        update_option('fetchto_settings', $settings);
        wp_redirect(admin_url('options-general.php?page=fetchto'));
        exit;
    }

    public function display_order_meta_in_admin($order) {
        $courier_name = get_post_meta($order->get_id(), '_courier_name', true);
        $status = get_post_meta($order->get_id(), '_status', true);
        $awb = get_post_meta($order->get_id(), '_awb', true);

        

        if ($courier_name || $status || $awb) {
            echo '<h3>' . __('Fetchto Details', 'fetchto') . '</h3>';
            echo '<p><strong>' . __('Courier Name:', 'fetchto') . '</strong> ' . esc_html($courier_name) . '</p>';
            echo '<p><strong>' . __('Status:', 'fetchto') . '</strong> ' . esc_html($status) . '</p>';
            echo '<p><strong>' . __('AWB:', 'fetchto') . '</strong> ' . esc_html($awb) . '</p>';
        }
    }
}