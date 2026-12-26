<?php
// ficha_clinica.php?animal_id=5
// Devolve a ficha clínica de UM animal (com o nome, raça e idade) em JSON.
header("Content-Type: application/json; charset=utf-8");
require "config.php";

$id = (int) $_GET["animal_id"];
$resultado = $conn->query("SELECT animal.nome, animal.idade, raca.nome AS raca,
        COALESCE(ficha_clinica.vacinacao, 'Sem informação') AS vacinacao,
        COALESCE(ficha_clinica.desparasitacao, 'Sem informação') AS desparasitacao,
        COALESCE(ficha_clinica.esterilizacao, 'Sem informação') AS esterilizacao,
        COALESCE(ficha_clinica.historico_medico, 'Sem informação') AS historico_medico
    FROM animal
    LEFT JOIN raca ON animal.raca_id = raca.id
    LEFT JOIN ficha_clinica ON ficha_clinica.animal_id = animal.id
    WHERE animal.id = $id");
echo json_encode($resultado->fetch_assoc());