<?php
/**
 * Uninstall hook for Fetchto plugin.
 */

defined('WP_UNINSTALL_PLUGIN') || exit;

// Delete plugin options.
delete_option('fetchto_settings');