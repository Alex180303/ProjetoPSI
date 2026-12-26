<?php
// animais.php
// Devolve a lista de animais. Se vierem filtros no URL, só devolve os que os cumprem.
header("Content-Type: application/json; charset=utf-8");
require "config.php";

// parâmetro do URL => coluna da base de dados
$filtros = ["especie" => "especie.nome", "porte" => "porte.nome", "idade" => "animal.idade",
            "sexo" => "animal.sexo", "localidade" => "animal.localidade"];

$where = "WHERE 1=1";
foreach ($filtros as $parametro => $coluna) {
    if (!empty($_GET[$parametro])) {
        $valor = $conn->real_escape_string($_GET[$parametro]);
        $where .= " AND $coluna = '$valor'";
    }
}
    // favoritos: animais.php?ids=5,8,12 devolve só esses animais
    if (!empty($_GET["ids"])) {
        $ids = implode(",", array_map("intval", explode(",", $_GET["ids"])));
        $where .= " AND animal.id IN ($ids)";
    }

$resultado = $conn->query("SELECT animal.id, animal.nome, animal.idade, animal.localidade, raca.nome AS raca
                           FROM animal
                           LEFT JOIN raca ON animal.raca_id = raca.id
                           LEFT JOIN especie ON animal.especie_id = especie.id
                           LEFT JOIN porte ON animal.porte_id = porte.id
                           $where");
echo json_encode($resultado->fetch_all(MYSQLI_ASSOC));