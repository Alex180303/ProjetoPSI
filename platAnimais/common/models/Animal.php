<?php

namespace common\models;

use Yii;


/**
 * Esta e a classe de modelo para a tabela "animal".
 *
 * @property int $id
 * @property string $nome
 * @property int|null $idade
 * @property int $sexo
 * @property string|null $cor
 * @property string|null $descricao
 * @property int|null $porte_id
 * @property int $especie_id
 * @property int|null $raca_id
 * @property int|null $utilizador_id
 * @property int|null $associacao_id
 *
 * @property Especie $especie
 * @property Raca $especie0
 * @property User $utilizador
 */
class Animal extends \yii\db\ActiveRecord
{
    public $ficheiros;

    const SEXO_MACHO = 0;
    const SEXO_FEMEA = 1;

    /**
     * {@inheritdoc}
     */
    public static function tableName()
    {
        return 'animal';
    }

    public static function sexos(): array
    {
        return [
            self::SEXO_MACHO => 'Macho',
            self::SEXO_FEMEA => 'Fêmea',
        ];
    }

    public function getSexoLabel(): string
    {
        return self::sexos()[$this->sexo] ?? (string) $this->sexo;
    }

    /**
     * {@inheritdoc}
     */
    public function rules()
    {
        return [
            [['idade', 'cor', 'descricao', 'porte_id', 'raca_id', 'utilizador_id', 'associacao_id'], 'default', 'value' => null],
            [['nome', 'sexo', 'especie_id'], 'required'],
            [['idade', 'sexo', 'porte_id', 'especie_id', 'raca_id', 'utilizador_id', 'associacao_id'], 'integer'],
            [['descricao'], 'string'],
            [['nome'], 'string', 'max' => 100],
            [['cor'], 'string', 'max' => 50],
            [['ficheiros'], 'file', 'skipOnEmpty' => true, 'extensions' => 'png, jpg, jpeg, webp', 'maxFiles' => 5, 'maxSize' => 2 * 1024 * 1024],
            [['especie_id'], 'exist', 'skipOnError' => true, 'targetClass' => Especie::class, 'targetAttribute' => ['especie_id' => 'id']],
            [['especie_id', 'raca_id'], 'exist', 'skipOnError' => true, 'targetClass' => Raca::class, 'targetAttribute' => ['especie_id' => 'especie_id', 'raca_id' => 'id'],
                'when' => function ($model) {
                    return $model->raca_id !== null;
                }],
            [['utilizador_id'], 'exist', 'skipOnError' => true, 'targetClass' => User::class, 'targetAttribute' => ['utilizador_id' => 'id']],
        ];
    }

    /**
     * {@inheritdoc}
     */
    public function attributeLabels()
    {
        return [
            'id' => 'ID',
            'nome' => 'Nome',
            'idade' => 'Idade',
            'sexo' => 'Sexo',
            'cor' => 'Cor',
            'ficheiros' => 'Fotografias',
            'descricao' => 'Descricao',
            'porte_id' => 'Porte ID',
            'especie_id' => 'Especie ID',
            'raca_id' => 'Raca ID',
            'utilizador_id' => 'Utilizador ID',
            'associacao_id' => 'Associacao ID',
        ];
    }

    /**
     * Obtem a query para [[Especie]].
     *
     * @return \yii\db\ActiveQuery
     */
    public function getEspecie()
    {
        return $this->hasOne(Especie::class, ['id' => 'especie_id']);
    }

    /**
     * Obtem a query para [[Especie0]].
     *
     * @return \yii\db\ActiveQuery
     */
    public function getEspecie0()
    {
        return $this->hasOne(Raca::class, ['especie_id' => 'especie_id', 'id' => 'raca_id']);
    }

    /**
     * Obtem a query para [[Utilizador]].
     *
     * @return \yii\db\ActiveQuery
     */
    public function getUtilizador()
    {
        return $this->hasOne(User::class, ['id' => 'utilizador_id']);
    }

    public function getRaca()
    {
        return $this->hasOne(Raca::class, ['especie_id' => 'especie_id', 'id' => 'raca_id']);
    }

    public function getPorte()
    {
        return $this->hasOne(Porte::class, ['id' => 'porte_id']);
    }

    public function getAssociacao()
    {
        return $this->hasOne(Associacao::class, ['id' => 'associacao_id']);
    }

    public function getFotografias() // 1 1/6. relaçao 1:N atraves de animal_id
    {
        return $this->hasMany(Fotografia::class, ['animal_id' => 'id']);
    }

    public function fields()
    {
        $fields = parent::fields();
        $fields['fotografias'] = function () {
            return array_map(
                fn ($f) => \yii\helpers\Url::to('@web/' . $f->caminho, true),
                $this->fotografias
            );
        };
        return $fields;
    }

    public function temAdocoesAtivas(): bool
    {
        return Adocao::find()
            ->where(['animal_id' => $this->id])
            ->andWhere(['estado' => [Adocao::ESTADO_PENDENTE, Adocao::ESTADO_APROVADO]])
            ->exists();
    }




}
