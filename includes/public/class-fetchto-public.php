<?php
/**
 * The public-facing functionality of the plugin.
 */
class Fetchto_Public {
    private $plugin_name;
    private $version;
    public function __construct($plugin_name, $version) {
        $this->plugin_name = $plugin_name;
        $this->version = $version;
    }
    public function enqueue_styles() {
        wp_enqueue_style($this->plugin_name . '-public', FETCHTO_PLUGIN_URL . 'includes/public/css/fetchto-public.css', [], $this->version, 'all');
    }
    public function enqueue_scripts() {
        wp_enqueue_script($this->plugin_name . '-public', FETCHTO_PLUGIN_URL . 'includes/public/js/fetchto-public.js', ['jquery'], $this->version, true);
    }
    public function display_order_details($order) {
        $settings = get_option('fetchto_settings', []);
        $placement = $settings['shipping_details_placement'] ?? '';
        // Always display on View Order page if data exists, regardless of placement setting
        $courier_name = get_post_meta($order->get_id(), '_courier_name', true);
        $status = get_post_meta($order->get_id(), '_status', true);
        $awb = get_post_meta($order->get_id(), '_awb', true);
        if ($courier_name || $status || $awb) {
            echo '<h2 style="font-weight: bold; color: #2c3e50;">Fetchto Tracking Details</h2>';
            echo '<div class="fetchto-details-container" style="border: 1px solid #ddd; padding: 15px; border-radius: 5px; background-color: #f9f9f9; font-family: Arial, sans-serif;">';
            echo '<div style="display: flex; align-items: center; margin-bottom: 10px;"><strong>Courier Name:</strong> <span style="margin-left: 10px;">' . esc_html($courier_name) . '</span></div>';
            echo '<div style="display: flex; align-items: center; margin-bottom: 10px;"><strong>Status:</strong> <input type="checkbox" disabled ' . ($status ? 'checked' : '') . ' style="margin-left: 10px;" /> <span style="margin-left: 5px; font-weight: bold;">' . esc_html($status) . '</span></div>';
            echo '<div style="display: flex; align-items: center;"><strong>AWB:</strong> <span style="margin-left: 10px; font-weight: bold;">' . esc_html($awb) . '</span></div>';
            echo '</div>';
        }
    }
    public function add_footer_link() {
        $settings = get_option('fetchto_settings', []);
        $tracking_url = $settings['tracking_base_url'] ?? 'http://localhost:5174';
        echo '<div class="fetchto-footer-link" style="text-align: center; font-size: small; margin-top: 10px;">';
        echo __('Tracking:', 'fetchto') . ' <a href="' . esc_url($tracking_url) . '">' . esc_html($tracking_url) . '</a>';
        echo '</div>';
    }
}