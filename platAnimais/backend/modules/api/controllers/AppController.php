<?php
namespace backend\modules\api\controllers;

use Yii;
use yii\db\Expression;
use yii\db\Query;
use yii\filters\auth\HttpBearerAuth;
use yii\rest\Controller;

// Substitui os ficheiros da petpanion_api
class AppController extends Controller
{
    public function behaviors()
    {
        $behaviors = parent::behaviors();
        // só a adoção e o perfil exigem token
        $behaviors['authenticator'] = ['class' => HttpBearerAuth::class, 'only' => ['adocao', 'perfil']];
        return $behaviors;
    }

    // POST api/app/registo
    public function actionRegisto()
    {
        $dados = Yii::$app->request;
        $username = trim($dados->post('username', ''));
        $nome = trim($dados->post('nome', ''));
        $email = trim($dados->post('email', ''));
        $password = $dados->post('password', '');

        if ($username == '' || $nome == '' || $email == '' || strlen($password) < 5) {
            return $this->responder(false, 'Preencha todos os campos');
        }
        if ((new Query())->from('user')->where(['or', ['email' => $email], ['username' => $username]])->exists()) {
            return $this->responder(false, 'Email ou username já existe');
        }
        Yii::$app->db->createCommand()->insert('user', [
            'username' => $username,
            'nome' => $nome,
            'email' => $email,
            'password_hash' => Yii::$app->security->generatePasswordHash($password),
            'auth_key' => Yii::$app->security->generateRandomString(),
            'status' => 10,
            'created_at' => time(),
            'updated_at' => time(),
        ])->execute();

        return $this->responder(true, 'Conta criada');
    }

    // POST api/app/adocao
    public function actionAdocao()
    {
        $animalId = (int) Yii::$app->request->post('animal_id', 0);
        $pedido = ['animal_id' => $animalId, 'utilizador_id' => Yii::$app->user->id];

        if ($animalId <= 0) {
            return $this->responder(false, 'Dados em falta');
        }
        if ((new Query())->from('adocao')->where($pedido)->exists()) {
            return $this->responder(false, 'Já fizeste um pedido para este animal');
        }
        $pedido['data_submissao'] = new Expression('NOW()');
        $pedido['estado'] = 0; // Pendente
        Yii::$app->db->createCommand()->insert('adocao', $pedido)->execute();

        return $this->responder(true, 'Pedido submetido');
    }

    // POST api/app/perfil
    public function actionPerfil()
    {
        $nome = trim(Yii::$app->request->post('nome', ''));
        if ($nome == '') {
            return $this->responder(false, 'Dados em falta');
        }
        Yii::$app->db->createCommand()->update('user', ['nome' => $nome], ['id' => Yii::$app->user->id])->execute();

        return $this->responder(true, 'Alterações guardadas');
    }

    // GET api/app/filtros
    public function actionFiltros()
    {
        return [
            'especies' => (new Query())->select('nome')->from('especie')->column(),
            'portes' => (new Query())->select('nome')->from('porte')->column(),
            'idades' => (new Query())->select('idade')->distinct()->from('animal')->orderBy('idade')->column(),
            'sexos' => (new Query())->select('sexo')->distinct()->from('animal')->column(),
            'localidades' => (new Query())->select('localidade')->distinct()->from('animal')
                ->where(['not', ['localidade' => null]])->column(),
        ];
    }

    // GET api/app/animal?id=5
    public function actionAnimal($id)
    {
        return (new Query())
            ->select(['animal.id', 'animal.nome', 'animal.idade', 'animal.localidade', 'raca' => 'raca.nome'])
            ->from('animal')
            ->leftJoin('raca', 'animal.raca_id = raca.id')
            ->where(['animal.id' => (int) $id])
            ->one();
    }

    // GET api/app/ficha?animal_id=5
    public function actionFicha($animal_id)
    {
        $campos = ['animal.nome', 'animal.idade', 'raca' => 'raca.nome'];
        foreach (['vacinacao', 'desparasitacao', 'esterilizacao', 'historico_medico'] as $campo) {
            $campos[$campo] = new Expression("COALESCE(ficha_clinica.$campo, 'Sem informação')");
        }
        return (new Query())
            ->select($campos)
            ->from('animal')
            ->leftJoin('raca', 'animal.raca_id = raca.id')
            ->leftJoin('ficha_clinica', 'ficha_clinica.animal_id = animal.id')
            ->where(['animal.id' => (int) $animal_id])
            ->one();
    }

    private function responder($sucesso, $mensagem)
    {
        return ['success' => $sucesso, 'message' => $mensagem];
    }
}