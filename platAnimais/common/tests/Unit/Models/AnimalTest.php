<?php

namespace common\tests\Unit\Models;

use Codeception\Test\Unit;
use common\models\Animal;
use common\models\Especie;

class AnimalTest extends Unit
{
    public function testCamposObrigatorios()
    {
        $animal = new Animal();
        verify($animal->validate())->false();
        verify($animal->errors)->arrayHasKey('nome');
        verify($animal->errors)->arrayHasKey('especie_id');
    }

    public function testTiposDeDados()
    {
        $animal = new Animal(['nome' => str_repeat('a', 101), 'idade' => 'abc']);
        verify($animal->validate())->false();
        verify($animal->errors)->arrayHasKey('nome');
        verify($animal->errors)->arrayHasKey('idade');
    }

    public function testGravar()
    {
        $especie = new Especie(['nome' => 'Especie teste']);
        $especie->save();

        $animal = new Animal(['nome' => 'Bolinha', 'sexo' => Animal::SEXO_MACHO, 'especie_id' => $especie->id]);
        verify($animal->save())->true();
        verify($animal->temAdocoesAtivas())->false();
    }
}