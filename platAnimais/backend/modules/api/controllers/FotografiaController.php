<?php

namespace backend\modules\api\controllers;

use yii\filters\AccessControl;
use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;

class FotografiaController extends ActiveController
{
    public $modelClass = 'common\models\Fotografia';

    public function behaviors()
    {
        $behaviors = parent::behaviors();

        unset($behaviors['authenticator']);

        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class,
            'except' => ['options'],
        ];

        $behaviors['access'] = [
            'class' => AccessControl::class,
            'rules' => [
                // Qualquer utilizador autenticado pode ver as fotos.
                [
                    'allow' => true,
                    'actions' => ['index', 'view', 'options'],
                    'roles' => ['@'],
                ],
                // Só o admin altera ou apaga.
                [
                    'allow' => true,
                    'actions' => ['create', 'update', 'delete'],
                    'roles' => ['admin'],
                ],
            ],
        ];

        return $behaviors;
    }
}