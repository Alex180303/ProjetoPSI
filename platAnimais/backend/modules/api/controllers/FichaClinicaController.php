<?php

namespace backend\modules\api\controllers;

use Yii;
use yii\rest\ActiveController;

class FichaClinicaController extends ActiveController
{
    public $modelClass = 'common\models\FichaClinica';



    public function actionVacinacao()
    {
        $modelClass = new $this->modelClass;
        $recs = $modelClass::find()->select(['vacinacao'])->all();
        return $recs;
    }


    public function actionDesparasitacao()
    {
        $modelClass = new $this->modelClass;
        $recs = $modelClass::find()->select(['desparasitacao'])->all();
        return $recs;
    }


    public function actionEsterilizacao()
    {
        $modelClass = new $this->modelClass;
        $recs = $modelClass::find()->select(['vacinacao'])->all();
        return $recs;
    }

    public function actionPorAnimal($animal_id)
    {
        $fichamodel = $this->modelClass;
        return $fichamodel::find()->where(['animal_id' => $animal_id])->all();
    }



    public function actionPostfichaclinica()
    {
        $fichamodel = new $this->modelClass;
        $fichamodel->vacinacao = 'sem';
        $fichamodel->desparasitacao = 'sem';
        $fichamodel->esterilizacao = 0;
        $fichamodel->historico_medico = 'sem';
        $fichamodel->animal_id = 4;
        $fichamodel->save();

        return $fichamodel;
    }

    public function actionDeletefichaclinica($fichaclinica)
    {
        $fichamodel = new $this->modelClass;
        $resc = $fichamodel::deleteAll(['id' => $fichaclinica]);
        return $resc;
    }


    public function actionPutfichaclinica($fichaclinica)
    {
        $ficha = ($this->modelClass)::findOne($fichaclinica);
        if ($ficha === null) {
            throw new \yii\web\NotFoundHttpException("Ficha clínica não encontrada.");
        }

        $ficha->load(Yii::$app->request->getBodyParams(), '');
        if ($ficha->save()) {
            return $ficha;
        }
        return $ficha->getErrors();
    }


}
