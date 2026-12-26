<?php
// filtros.php
// Devolve as opções dos spinners (espécie, porte, idade, sexo, localidade) em JSON.
header("Content-Type: application/json; charset=utf-8");
require "config.php";

// Corre uma query e devolve só a lista de valores (ex: ["Cão","Gato"])
function lista($conn, $sql) {
    $linhas = $conn->query($sql)->fetch_all(MYSQLI_ASSOC);
    return array_column($linhas, "opcao");
}

echo json_encode([
    "especies"    => lista($conn, "SELECT nome AS opcao FROM especie"),
    "portes"      => lista($conn, "SELECT nome AS opcao FROM porte"),
    "idades"      => lista($conn, "SELECT DISTINCT idade AS opcao FROM animal ORDER BY idade"),
    "sexos"       => lista($conn, "SELECT DISTINCT sexo AS opcao FROM animal"),
    "localidades" => lista($conn, "SELECT DISTINCT localidade AS opcao FROM animal WHERE localidade IS NOT NULL")
]);