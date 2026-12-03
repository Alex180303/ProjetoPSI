<?php

namespace backend\models;

use Yii;
use yii\base\Model;
use common\models\User;

class UserForm extends Model
{
    public $username;
    public $email;
    public $password;
    public $status = User::STATUS_ACTIVE;
    public $role;

    private $_user;

    public function __construct(?User $user = null, $config = [])
    {
        parent::__construct($config);
        $this->_user = $user;

        if ($user) {
            $this->username = $user->username;
            $this->email = $user->email;
            $this->status = $user->status;
            $roles = array_keys(Yii::$app->authManager->getRolesByUser($user->id));
            $this->role = $roles[0] ?? null;
        }
    }

    public function rules(): array
    {
        $filter = $this->_user ? ['<>', 'id', $this->_user->id] : null;

        return [
            [['username', 'email', 'role', 'status'], 'required'],
            ['username', 'trim'],
            ['username', 'string', 'min' => 2, 'max' => 255],
            ['username', 'unique', 'targetClass' => User::class, 'filter' => $filter],
            ['email', 'trim'],
            ['email', 'email'],
            ['email', 'unique', 'targetClass' => User::class, 'filter' => $filter],
            ['password', 'required', 'when' => function () { return !$this->_user; }],
            ['password', 'string', 'min' => 6],
            ['role', 'in', 'range' => array_keys(Yii::$app->authManager->getRoles())],
            ['status', 'in', 'range' => [User::STATUS_ACTIVE, User::STATUS_INACTIVE]],
        ];
    }

    public function save(): bool
    {
        if (!$this->validate()) {
            return false;
        }

        $user = $this->_user ?: new User();
        $user->username = $this->username;
        $user->email = $this->email;
        $user->status = $this->status;

        if ($this->password) {
            $user->setPassword($this->password);
        }
        if ($user->isNewRecord) {
            $user->generateAuthKey();
            $user->generateEmailVerificationToken();
        }

        if (!$user->save()) {
            return false;
        }

        $auth = Yii::$app->authManager;
        $auth->revokeAll($user->id);
        $auth->assign($auth->getRole($this->role), $user->id);

        $this->_user = $user;
        return true;
    }

    public function getUser(): ?User
    {
        return $this->_user;
    }
}