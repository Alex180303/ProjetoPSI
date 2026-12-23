<?php
header("Content-Type: application/json; charset=utf-8");
require "config.php";

$resultado = $conn->query("SELECT animal.id, animal.nome, animal.idade, animal.localidade, raca.nome AS raca
                           FROM animal
                           LEFT JOIN raca ON animal.raca_id = raca.id");
echo json_encode($resultado->fetch_all(MYSQLI_ASSOC));