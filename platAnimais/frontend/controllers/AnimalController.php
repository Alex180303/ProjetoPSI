<?php

namespace frontend\controllers;

use yii\web\Controller;
use Yii;
use common\models\Animal; // ou frontend\models\Animal (confirma em que pasta está o teu Animal.php)

class AnimalController extends Controller
{
    public function actionCreate()
    {
        if (!Yii::$app->user->can('criarAnimal')) {
            throw new \yii\web\ForbiddenHttpException();
        }

        // Código da ação para criar o animal
    }

    public function actionIndex()
    {
        $animais = Animal::find()->all();
        return $this->render('//site/listaAnimais', [
            'animais' => $animais,
        ]);
    }

    public function actionListaAnimais()
    {
        $animais = Animal::find()->all();
        return $this->render('//site/listaAnimais', [
            'animais' => $animais,
        ]);
    }
}