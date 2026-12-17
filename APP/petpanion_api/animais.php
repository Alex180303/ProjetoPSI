<?php
header("Content-Type: application/json; charset=utf-8");
require "config.php";

$resultado = $conn->query("SELECT id, nome, raca, idade, localizacao FROM animais");
echo json_encode($resultado->fetch_all(MYSQLI_ASSOC));