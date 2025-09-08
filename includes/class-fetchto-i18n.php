<?php
/**
 * Define the internationalization functionality.
 */

class Fetchto_i18n {
    public function load_plugin_textdomain() {
        load_plugin_textdomain(
            'fetchto',
            false,
            dirname(dirname(plugin_basename(__FILE__))) . '/languages/'
        );
    }
}