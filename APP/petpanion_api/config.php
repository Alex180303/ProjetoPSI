<?php
// WampServer defaults: user "root" with an empty password
$conn = new mysqli("localhost", "root", "", "petpanion");
$conn->set_charset("utf8mb4");
