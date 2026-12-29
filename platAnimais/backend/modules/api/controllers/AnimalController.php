<?php
namespace backend\modules\api\controllers;

use Yii;
use yii\db\Query;
use yii\rest\Controller;

class AnimalController extends Controller
{
    public function actionIndex()
    {
        $request = Yii::$app->request;
        $query = (new Query())
            ->select(['animal.id', 'animal.nome', 'animal.idade', 'animal.localidade', 'raca' => 'raca.nome'])
            ->from('animal')
            ->leftJoin('raca', 'animal.raca_id = raca.id')
            ->leftJoin('especie', 'animal.especie_id = especie.id')
            ->leftJoin('porte', 'animal.porte_id = porte.id')
            ->andFilterWhere([
                'especie.nome' => $request->get('especie'),
                'porte.nome' => $request->get('porte'),
                'animal.idade' => $request->get('idade'),
                'animal.sexo' => $request->get('sexo'),
                'animal.localidade' => $request->get('localidade'),
            ]);

        if ($request->get('ids')) { // favoritos
            $query->andWhere(['animal.id' => array_map('intval', explode(',', $request->get('ids')))]);
        }
        return $query->all();
    }
}