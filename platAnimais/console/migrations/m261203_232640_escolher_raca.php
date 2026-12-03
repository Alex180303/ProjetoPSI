<?php

use yii\db\Migration;

class m261203_232640_escolher_raca extends Migration
{
    public function safeUp(): void
    {
        $racas = [
            'Cão' => [
                'Labrador', 'Pastor Alemão', 'Golden Retriever', 'Caniche', 'Beagle',
                'Boxer', 'Rottweiler', 'Podengo', 'Serra da Estrela', 'Husky Siberiano',
            ],
            'Gato' => [
                'Europeu Comum', 'Siamês', 'Persa', 'Maine Coon', 'Angorá', 'Bengal',
            ],
            'Passaro' => [
                'Canário', 'Periquito', 'Caturra', 'Agapornis', 'Papagaio-cinzento',
            ],
            'Hamster' => [
                'Sírio', 'Anão Russo', 'Anão de Roborovski', 'Chinês',
            ],
            'Coelho' => [
                'Anão', 'Angorá', 'Holandês', 'Rex', 'Gigante de Flandres',
            ],
        ];

        foreach ($racas as $nomeEspecie => $lista) {
            $especieId = (new \yii\db\Query())
                ->select('id')
                ->from('{{%especie}}')
                ->where(['nome' => $nomeEspecie])
                ->scalar($this->db);

            if (!$especieId) {
                echo "Espécie '$nomeEspecie' não encontrada, a saltar.\n";
                continue;
            }

            foreach ($lista as $nome) {
                $existe = (new \yii\db\Query())
                    ->from('{{%raca}}')
                    ->where(['especie_id' => $especieId, 'nome' => $nome])
                    ->exists($this->db);

                if (!$existe) {
                    $this->insert('{{%raca}}', [
                        'nome' => $nome,
                        'especie_id' => $especieId,
                    ]);
                }
            }
        }
    }

    public function safeDown(): void
    {
        // Seed de dados: não remove, para não apagar raças já usadas por animais.
    }
}
