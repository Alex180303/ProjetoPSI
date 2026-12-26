<?php
// animal.php?id=5
// Devolve UM animal em JSON (objeto), o que tem o id recebido no URL.
// Usado pela AnuncioActivity para mostrar o detalhe do animal clicado.

header("Content-Type: application/json; charset=utf-8");
require "config.php";

$id = (int) $_GET["id"];
$resultado = $conn->query("SELECT animal.id, animal.nome, animal.idade, animal.localidade, raca.nome AS raca
                           FROM animal
                           LEFT JOIN raca ON animal.raca_id = raca.id
                           WHERE animal.id = $id");
echo json_encode($resultado->fetch_assoc());