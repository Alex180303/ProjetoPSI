<?php

namespace backend\modules\api\controllers;

use yii\rest\ActiveController;
use yii\web\NotFoundHttpException;

class NotificacoesController extends ActiveController
{
    public $modelClass = 'common\models\notificacao';
}
