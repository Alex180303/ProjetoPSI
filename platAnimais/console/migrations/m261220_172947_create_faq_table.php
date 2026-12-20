<?php

use yii\db\Migration;

/**
 * Handles the creation of table `{{%faq}}`.
 */
class m261220_172947_create_faq_table extends Migration
{

    public function safeUp()
    {
        $this->createTable('{{%faq}}', [
            'id' => $this->primaryKey(),
            'pergunta' => $this->string(255)->notNull(),
            'resposta' => $this->text()->notNull(),
            'ordem' => $this->integer()->notNull()->defaultValue(0),
            'estado' => $this->smallInteger()->notNull()->defaultValue(1),
        ]);
    }

    public function safeDown()
    {
        $this->dropTable('{{%faq}}');
    }
}
