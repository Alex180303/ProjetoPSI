<?php

namespace frontend\controllers;

use common\models\FichaClinica;
use yii\web\Controller;
use Yii;
use common\models\Animal;
use yii\web\NotFoundHttpException;

// ou frontend\models\Animal (confirma em que pasta está o teu Animal.php)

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
        return $this->actionListaAnimais();
    }

    public function actionListaAnimais()
    {
        $adotados = \common\models\Adocao::find()
            ->select('animal_id')
            ->where(['estado' => \common\models\Adocao::ESTADO_APROVADO]);

        $request = Yii::$app->request;

        $animais = Animal::find()
            ->joinWith('raca')
            ->where(['not in', 'animal.id', $adotados])
            ->andFilterWhere(['like', 'animal.localidade', $request->get('zona')])
            ->andFilterWhere(['like', 'raca.nome', $request->get('raca')])
            ->andFilterWhere(['animal.idade' => $request->get('idade')])
            ->all();

        $racas = \yii\helpers\ArrayHelper::map(
            \common\models\Raca::find()->orderBy('nome')->all(), 'nome', 'nome'
        );

        return $this->render('//site/listaAnimais', [
            'animais' => $animais,
            'racas' => $racas,
            'idades' => $this->listaIdades(),
        ]);
    }

    private function listaIdades()
    {
        $idades = Animal::find()->select('idade')->distinct()
            ->where(['not', ['idade' => null]])->orderBy('idade')->column();

        return array_combine($idades, $idades);
    }

    public function actionView(int $id): string
    {
        $animal = Animal::find()
            ->with(['fotografias', 'especie', 'raca', 'porte'])
            ->where(['id' => $id])
            ->one();

        if ($animal === null) {
            throw new NotFoundHttpException('Animal não encontrado.');
        }

        $ficha = FichaClinica::findOne(['animal_id' => $animal->id]);

        return $this->render('//site/animal', [
            'animal' => $animal,
            'ficha' => $ficha,
        ]);
    }
}