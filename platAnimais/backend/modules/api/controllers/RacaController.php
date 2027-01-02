<?php

namespace backend\modules\api\controllers;

use yii\filters\AccessControl;
use yii\filters\auth\httpbearerAuth;
use yii\rest\ActiveController;

class RacaController extends ActiveController
{

    public $modelClass = 'common\models\Raca';

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $publicas = ['index', 'view'];

        $behaviors['authenticator'] = ['class' => HttpBearerAuth::class, 'except' => $publicas];
        $behaviors['access'] = [
            'class' => AccessControl::class,
            'except' => $publicas,
            'rules' => [['allow' => true, 'roles' => ['admin']]],
        ];
        return $behaviors;
    }


}
