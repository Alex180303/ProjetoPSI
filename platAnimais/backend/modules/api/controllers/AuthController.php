<?php
namespace backend\modules\api\controllers;

use Yii;
use common\models\User;
use yii\rest\Controller;

class AuthController extends Controller
{
    public function actionLogin()
    {
        $email = Yii::$app->request->post('email');
        $password = Yii::$app->request->post('password');
        $user = User::findOne(['email' => $email, 'status' => User::STATUS_ACTIVE]);

        if ($user && $password && $user->validatePassword($password)) {
            return ['success' => true, 'token' => $user->auth_key,
                'nome' => $user->nome ?: $user->username, 'email' => $user->email];
        }
        return ['success' => false, 'message' => 'Email ou password errados'];
    }
}