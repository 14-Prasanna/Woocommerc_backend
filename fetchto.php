<?php
/**
 * Plugin Name: Fetchto WooCommerce Integration
 * Plugin URI: http://example.com
 * Description: Integrates WooCommerce with Spring Boot backend for encrypted order processing and webhook updates.
 * Version: 1.0.0
 * Author: Your Name
 * Author URI: http://example.com
 * License: GPL-2.0+
 * Text Domain: fetchto
 * Domain Path: /languages
 * Requires at least: 6.0
 * Requires PHP: 7.4
 * WC requires at least: 8.0
 * WC tested up to: 8.5
 */

defined('ABSPATH') || exit;

define('FETCHTO_VERSION', '1.0.0');
define('FETCHTO_PLUGIN_DIR', plugin_dir_path(__FILE__));
define('FETCHTO_PLUGIN_URL', plugin_dir_url(__FILE__));
define('FETCHTO_BACKEND_URL', 'http://localhost:8081'); // Adjust if needed for production.
define('FETCHTO_WEBHOOK_ENDPOINT', 'fetchto/v1/update-awb');

// Load required classes.
require_once FETCHTO_PLUGIN_DIR . 'includes/class-fetchto-loader.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/class-fetchto-i18n.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/class-fetchto.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/encryption/class-fetchto-encryption.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/webhook/class-fetchto-webhook.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/admin/class-fetchto-admin.php';
require_once FETCHTO_PLUGIN_DIR . 'includes/public/class-fetchto-public.php';

// Initialize the plugin.
function run_fetchto() {
    $plugin = new Fetchto();
    $plugin->run();
}
run_fetchto();