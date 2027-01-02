<?php

declare(strict_types=1);

namespace common\tests\Unit\Models;

use Codeception\Test\Unit;
use common\fixtures\UserFixture;
use common\models\LoginForm;
use common\tests\Support\UnitTester;
use Yii;

final class LoginFormTest extends Unit
{
    protected UnitTester $tester;
    public function _fixtures(): array
    {
        return [
            'user' => [
                'class' => UserFixture::class,
                'dataFile' => codecept_data_dir() . 'user.php',
            ],
        ];
    }

    public function testLoginNoUser(): void
    {
        $model = new LoginForm(
            [
                'email' => 'nao_existe@teste.com',
                'password' => 'not_existing_password',
            ],
        );

        verify($model->login())
            ->false();
        verify(Yii::$app->user->isGuest)
            ->true();
    }

    public function testLoginWrongPassword(): void
    {
        $model = new LoginForm(
            [
                'email' => 'nicole.paucek@schultz.info',
                'password' => 'wrong_password',
            ],
        );

        verify($model->login())
            ->false();
        verify($model->errors)
            ->arrayHasKey('password');
        verify(Yii::$app->user->isGuest)
            ->true();
    }

    public function testLoginCorrect(): void
    {
        $model = new LoginForm(
            [
                'email' => 'nicole.paucek@schultz.info',
                'password' => 'password_0',
            ],
        );

        verify($model->login())
            ->true();
        verify($model->errors)
            ->arrayHasNotKey('password');
        verify(Yii::$app->user->isGuest)
            ->false();
    }
}
