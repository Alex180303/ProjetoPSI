<?php

namespace backend\modules\api\controllers;

use yii\filters\auth\HttpBearerAuth;
use yii\rest\ActiveController;

class AssociacoesController extends ActiveController
{

    public $modelClass = 'common\models\Associacao';

    public function behaviors()
    {
        $behaviors = parent::behaviors();
        $behaviors['authenticator'] = [
            'class' => HttpBearerAuth::class,
        ];
        return $behaviors;
    }

    public function actionPostassociacoes(){
        $associacaomodel = new $this->modelClass;
        $associacaomodel->nome = 'Sem nome';
        $associacaomodel->Morada = 'Sem morada';
        $associacaomodel->Telefone = 'Sem Telefone';
        $associacaomodel->latitude = 0;
        $associacaomodel->longitude = 0;
        $associacaomodel->save();

        return $associacaomodel;
    }


    public function actionDelassociacoes($nomeassociacao){
        $associacaomodel = new $this->modelClass;
        $resc = $associacaomodel::deleteAll(['nome' => $nomeassociacao]);
        return $resc;
    }

}
