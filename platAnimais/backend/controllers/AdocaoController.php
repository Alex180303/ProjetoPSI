<?php

namespace backend\controllers;

use common\models\Adocao;
use backend\models\AdocaoSearch;
use Yii;
use yii\web\ForbiddenHttpException;
use yii\filters\AccessControl;
use yii\web\Controller;
use yii\web\NotFoundHttpException;
use yii\filters\VerbFilter;

/**
 * Controlador CRUD de Adoções no backend.
 *
 * Permite gerir pedidos/registos de adoção (listar, ver, criar, editar, remover).
 * Acesso protegido por RBAC: requer a permissão para avaliar candidaturas.
 */
class AdocaoController extends Controller
{
    /**
     * @inheritDoc
     *
     * Behaviors:
     * - AccessControl: restringe todas as ações deste controlador a utilizadores com CANDIDATURA_AVALIAR.
     * - VerbFilter: obriga a que a eliminação seja feita via POST.
     */
    public function behaviors()     //verifica se tens a permissão avaliarCandidatura
    {
        return array_merge(
            parent::behaviors(),
            [
                'access' => [
                    'class' => AccessControl::class,
                    'rules' => [
                        ['allow' => true, 'roles' => ['avaliarCandidatura']],
                    ],
                ],
                'verbs' => [
                    'class' => VerbFilter::className(),
                    'actions' => [
                        'delete' => ['POST'],
                        'aprovar' => ['POST'],
                        'recusar' => ['POST'],
                    ],
                ],
            ]
        );
    }

    /**
     * Lista todos os modelos Adocao com suporte a pesquisa/filtros.
     */
    public function actionIndex() //define quem pode entrar e que ações exigem POST
    {
        $searchModel = new AdocaoSearch();
        $dataProvider = $searchModel->search($this->request->queryParams);

        return $this->render('index', [
            'searchModel' => $searchModel,
            'dataProvider' => $dataProvider,
        ]);
    }

    /**
     * Mostra os detalhes de um registo de adoção.
     *
     * @param int $id ID
     * @throws NotFoundHttpException se o modelo não existir.
     */
    public function actionView($id) //lista e pesquisa
    {
        return $this->render('view', [
            'model' => $this->findModel($id),
        ]);
    }

    /**
     * Cria um novo registo de adoção.
     * Em caso de sucesso, redireciona para a view do registo criado.
     */
    public function actionCreate() //recebe o formulário e grava
    {
        $model = new Adocao();

        if ($this->request->isPost) {
            if ($model->load($this->request->post()) && $model->save()) {
                return $this->redirect(['view', 'id' => $model->id]);
            }
        } else {
            $model->loadDefaultValues();
        }

        return $this->render('create', [
            'model' => $model,
        ]);
    }

    /**
     * Atualiza um registo de adoção existente.
     *
     * @param int $id ID
     * @throws NotFoundHttpException se o modelo não existir.
     */
    public function actionUpdate($id)  //recebe o formulário e grava
    {
        $model = $this->findModel($id);

        if ($this->request->isPost && $model->load($this->request->post()) && $model->save()) {
            return $this->redirect(['view', 'id' => $model->id]);
        }

        return $this->render('update', [
            'model' => $model,
        ]);
    }

    /**
     * Remove um registo de adoção e redireciona para a listagem.
     *
     * @param int $id ID
     * @throws NotFoundHttpException se o modelo não existir.
     */
    public function actionDelete($id)  //elimina
    {
        $this->findModel($id)->delete();

        return $this->redirect(['index']);
    }


    public function actionAprovar($id) //O mudarEstado procura a adoção, altera o estado e grava
    {
        return $this->mudarEstado($id, Adocao::ESTADO_APROVADO);
    }


    public function actionRecusar($id)
    {
        return $this->mudarEstado($id, Adocao::ESTADO_RECUSADO);
    }


    private function mudarEstado($id, $estado)
    {
        $model = $this->findModel($id);
        $model->estado = $estado;
        $model->save(false);

        if ($estado == Adocao::ESTADO_APROVADO) { //quando um animal é aprovado para um utilizador, ele vira recusado para outros que tenham pedido adoçao do mesmo animal
            $outras = Adocao::findAll([
                'animal_id' => $model->animal_id,
                'estado' => Adocao::ESTADO_PENDENTE,
            ]);

            foreach ($outras as $outra) {
                $outra->estado = Adocao::ESTADO_RECUSADO;
                $outra->save(false);
            }
        }

        return $this->redirect(['index']);
    }

    /**
     *
     * @param int $id ID
     * @return Adocao
     * @throws NotFoundHttpException
     */
    protected function findModel($id) //procura o registo ou dá 404
    {
        if (($model = Adocao::findOne(['id' => $id])) !== null) {
            return $model;
        }

        throw new NotFoundHttpException('The requested page does not exist.');
    }
}