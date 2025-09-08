<div class="wrap">
    <h1><?php esc_html_e('Fetchto Settings', 'fetchto'); ?></h1>
    <form method="post" action="options.php">
        <?php
        settings_fields('fetchto_group');
        do_settings_sections('fetchto');
        submit_button(__('Save', 'fetchto'));
        ?>
    </form>

    <h2><?php esc_html_e('Reset Settings', 'fetchto'); ?></h2>
    <p><?php esc_html_e('Click the button below to reset the Seller ID, Secret Key, and HMAC Key.', 'fetchto'); ?></p>
    <form method="post" action="<?php echo esc_url(admin_url('admin-post.php')); ?>">
        <input type="hidden" name="action" value="fetchto_reset_settings">
        <?php wp_nonce_field('fetchto_reset'); ?>
        <?php submit_button(__('Reset Fetchto Settings', 'fetchto')); ?>
    </form>

    <h2><?php esc_html_e('Help', 'fetchto'); ?></h2>
    <p><?php esc_html_e('To receive order updates via webhook:', 'fetchto'); ?></p>
    <ol>
        <li><?php esc_html_e('Configure the backend to send encrypted POST requests to: ', 'fetchto'); ?><?php echo esc_url(rest_url(FETCHTO_WEBHOOK_ENDPOINT)); ?></li>
        <li><?php esc_html_e('Ensure the payload includes sellerId, wooOrderId, courier_name, AWB, and status.', 'fetchto'); ?></li>
        <li><?php esc_html_e('The plugin will decrypt and update the order with tracking details and status.', 'fetchto'); ?></li>
    </ol>
</div>