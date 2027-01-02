<?php

namespace backend\tests\Functional;

use backend\tests\Support\FunctionalTester;
use common\fixtures\UserFixture;
use common\models\Animal;
use common\models\Especie;
use Yii;

class AnimalCest
{
    public function _fixtures()
    {
        return ['user' => ['class' => UserFixture::class, 'dataFile' => codecept_data_dir() . 'login_data.php']];
    }

    public function criarAnimal(FunctionalTester $I)
    {
        $user = $I->grabFixture('user', 0);
        $auth = Yii::$app->authManager;
        $auth->revokeAll($user->id);
        $auth->assign($auth->getRole('admin'), $user->id);

        $especie = new Especie(['nome' => 'Especie teste']);
        $especie->save();

        $I->amLoggedInAs($user);
        $I->amOnRoute('/animal/create');
        $I->submitForm('.animal-form form', [
            'Animal[nome]' => 'Bolinha',
            'Animal[sexo]' => Animal::SEXO_MACHO,
            'Animal[especie_id]' => $especie->id,
        ]);

        $I->seeRecord(Animal::class, ['nome' => 'Bolinha']);
    }
}