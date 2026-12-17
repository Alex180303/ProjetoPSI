<?php

namespace backend\modules\api\controllers;

use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;
use yii\filters\AccessControl;

class AssociacoesController extends ActiveController
{

    public $modelClass = 'common\models\Associacao';

    public function behaviors()
    {
        $behaviors = parent::behaviors();

        unset($behaviors['authenticator']);

        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class,
            'except' => ['index', 'view', 'associacoes'],
        ];

        $behaviors['access'] = [
            'class' => AccessControl::class,
            'except' => ['index', 'view', 'associacoes'],
            'rules' => [
                [
                    'allow' => true,
                    'verbs' => ['POST', 'PUT', 'DELETE'],
                    'roles' => ['admin'],
                ],
            ],
        ];

        return $behaviors;
    }

    public function actionPostassociacoes(){
        $associacaomodel = new $this->modelClass;
        $associacaomodel->nome= '';
        $associacaomodel->morada = '';
        $associacaomodel->telefone = '';
        $associacaomodel->latitude = 0;
        $associacaomodel->longitude = 0;
        $associacaomodel->save();

        return $associacaomodel;
    }


    public function actionDelassociacoes($nomeassociacao){
        $associacaomodel = new $this->modelClass;
        $resc = $associacaomodel::deleteAll(['nome' => $nomeassociacao]);
        return ['deleted' => $resc];
    }

    public function actionPutassociacoes($id)
    {
        $associacao = ($this->modelClass)::findOne($id);
        if ($associacao === null) {
            throw new \yii\web\NotFoundHttpException("Associacao não encontrada.");
        }

        $associacao->load(\Yii::$app->request->getBodyParams(), '');
        if ($associacao->save()) {
            return $associacao;
        }
        return $associacao->getErrors();
    }



}
