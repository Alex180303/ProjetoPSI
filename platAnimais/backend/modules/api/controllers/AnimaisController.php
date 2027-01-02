<?php

    namespace backend\modules\api\controllers;

    use yii\rest\ActiveController;
    use Yii;
    use common\models\Adocao;
    use common\models\Animal;
    use yii\web\ConflictHttpException;
    use yii\web\NotFoundHttpException;
    use yii\web\ServerErrorHttpException;

    class AnimaisController extends ActiveController
    {

        public $modelClass = 'common\models\Animal';
        public function behaviors()
        {
            $behaviors = parent::behaviors();
            // ações de consulta, abertas a todos
            $publicas = ['index', 'view', 'count', 'nomes', 'especie', 'idade', 'cor',
                'especiepornome', 'idadepornome'];

            $behaviors['authenticator'] = ['class' => HttpBearerAuth::class, 'except' => $publicas];
            $behaviors['access'] = [
                'class' => AccessControl::class,
                'except' => $publicas,
                'rules' => [['allow' => true, 'roles' => ['admin']]],
            ];
            return $behaviors;
        }

        public function actions()
        {
            $actions = parent::actions();
            unset($actions['delete']);
            return $actions;
        }

        public function actionCount()
        {
            $animalModel = new $this->modelClass;
            $recs = $animalModel::find()->all();
            return ['count' => count($recs)];
        }


        public function actionNomes()
        {
            $animalModel = new $this->modelClass;
            $recs = $animalModel::find()->select(['nome'])->all();
            return $recs;
        }

        public function actionEspecie()
        {
            $animalModel = new $this->modelClass;
            return $animalModel::find()
                ->joinWith('especie')
                ->asArray()
                ->all();
        }



        public function actionIdade()
        {
            $animalModel = new $this->modelClass;
            return $animalModel::find()->select(['idade'])->all();
        }

        public function actionCor()
        {
            $animalModel = new $this->modelClass;
            return $animalModel::find()->select(['cor'])->all();
        }


        public function actionIdadepornome($nomeanimal)
        {
            $animalModel = new $this->modelClass;
            return $animalModel::find()->select(['idade'])->where(['nome' => $nomeanimal])->all();
        }

        public function actionDelpornome($nomeanimal)
        {
            $animais = Animal::find()->where(['nome' => $nomeanimal])->all();
            if ($animais === []) {
                throw new NotFoundHttpException('Não existem animais com esse nome.');
            }

            foreach ($animais as $animal) {
                if ($animal->temAdocoesAtivas()) {
                    throw new ConflictHttpException('O animal tem pedidos de adoção ativos.');
                }

                Adocao::deleteAll(['animal_id' => $animal->id, 'estado' => Adocao::ESTADO_RECUSADO]);
                $animal->delete();
            }
        }



        public function actionPutidadepornome($nomeanimal) //altera
        {
            // Lê o novo valor de idade enviado no pedido.
            $nova_idade = \Yii::$app->request->post('idade');
            $animalModel = new $this->modelClass;

            // Procura um registo pelo nome e atualiza o campo idade.
            $ret = $animalModel::findOne(['nome' => $nomeanimal]);
            if ($ret) {
                $ret->idade = $nova_idade;
                $ret->save();
            } else {
                throw new \yii\web\NotFoundHttpException("Nome de animal não existe");
            }
        }

        public function actionEspeciepornome($nomeanimal)
        {
            $animalModel = new $this->modelClass;
            return $animalModel::find()
                ->joinWith('especie')
                ->where(['animal.nome' => $nomeanimal])
                ->asArray()
                ->all();
        }

        public function actionPostanimalvazio() //cria com um endereço proprio
        {
            $animalmodel = new $this->modelClass;
            $animalmodel->nome = 'Sem nome';
            $animalmodel->idade = 0;
            $animalmodel->sexo = 0;
            $animalmodel->especie_id = 1;
            $animalmodel->cor = ' ';
            $animalmodel->descricao = ' ';
            $animalmodel->save();

            return $animalmodel;
        }

        public function actionDelete($id)
        {
            $animal = Animal::findOne($id);
            if ($animal === null) {
                throw new NotFoundHttpException('O animal não existe.');
            }

            // Bloqueia se houver pedidos pendentes ou aprovados.
            if ($animal->temAdocoesAtivas()) {
                throw new ConflictHttpException('Não é possível eliminar um animal com pedidos de adoção pendentes ou aprovados.');
            }

            // Guarda os caminhos antes de apagar, para remover os ficheiros só se correr bem.
            $ficheiros = array_map(
                fn ($f) => Yii::getAlias('@backend/web/') . $f->caminho,
                $animal->fotografias
            );

            $transacao = Yii::$app->db->beginTransaction();
            try {
                // Remove os pedidos recusados, que a FK (RESTRICT) não deixa ficar.
                Adocao::deleteAll(['animal_id' => $animal->id, 'estado' => Adocao::ESTADO_RECUSADO]);
                $animal->delete();
                $transacao->commit();
            } catch (\Throwable $e) {
                $transacao->rollBack();
                throw new ServerErrorHttpException('Não foi possível eliminar o animal.');
            }

            foreach ($ficheiros as $ficheiro) {
                if (is_file($ficheiro)) {
                    unlink($ficheiro);
                }
            }

            Yii::$app->response->statusCode = 204;
            return null;
        }


    }