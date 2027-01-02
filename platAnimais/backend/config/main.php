<?php

$params = array_merge(
    require __DIR__ . '/../../common/config/params.php',
    require __DIR__ . '/../../common/config/params-local.php',
    require __DIR__ . '/params.php',
    require __DIR__ . '/params-local.php'
);

return [
    'id' => 'app-backend',
    'basePath' => dirname(__DIR__),
    'controllerNamespace' => 'backend\controllers',
    'bootstrap' => ['log'],
    'modules' => [ 'api' => [ 'class' => 'backend\modules\api\ModuleAPI', ], ],
    'components' => [
        'request' => [
            'csrfParam' => '_csrf-backend',
            'parsers' => [
                'application/json' => 'yii\web\JsonParser',
            ],
        ],
        'user' => [
            'identityClass' => \common\models\User::class,
            'enableAutoLogin' => true,
            'identityCookie' => ['name' => '_identity-backend', 'httpOnly' => true],
        ],
        'session' => [
            'name' => 'advanced-backend',
        ],
        'log' => [
            'traceLevel' => YII_DEBUG ? 3 : 0,
            'targets' => [
                [
                    'class' => \yii\log\FileTarget::class,
                    'levels' => ['error', 'warning'],
                ],
            ],
        ],
        'errorHandler' => [
            'errorAction' => 'site/error',
        ],
        // Gestão de URLs "bonitas"
        'urlManager' => [
            'enablePrettyUrl' => true,
            'showScriptName' => false,
            'rules' => [
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/animais',          //todo:: A funcionar tudo
                    'pluralize' => false,
                    'extraPatterns' => [
                        'GET count' => 'count',                         // Contagem total de animais
                        'GET nomes' => 'nomes',                         // Lista de nomes
                        'GET especie/{nomeanimal}' => 'especiepornome', // Lista de espécies por nome
                        'GET especie' => 'especie',                     // Lista de especies
                        'GET idade' => 'idade',                         // Lista de idades
                        'GET idade/{nomeanimal}' => 'idadepornome',     // Idade por nome
                        'GET cor' => 'cor',                             // Lista de Cores
                        'POST vazio' => 'postanimalvazio',              // Adicionar animais (api/animais)
                        'DELETE {nomeanimal}' => 'delpornome',          // Apagar por nome
                        'PUT {nomeanimal}' => 'putidadepornome',        // Atualizar idade por nome

                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                        '{nomeanimal}' => '<nomeanimal:\\w+>',
                    ],
                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/adocao',               //todo:: A funcionar com acesso do admim ou com o dono
                    'pluralize' => false,
                    'extraPatterns' => [
                        'GET {id}' => 'view',
                        'POST {id}' => 'create',
                        'PUT {id}/aprovado' => 'aprovado',          //Lista para a adocao ficar aprovado (ex: adocao/1/aprovado)
                        'PUT {id}/pendente' => 'pendente',          //Lista para a adocao ficar pendente
                        'PUT {id}/rejeitado' => 'rejeitado',        //Lista para a adocao ficar rejeitado
                        'DELETE {id}' => 'delete'
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                    ],
                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/especie',          //todo:: A funcionar
                    'extraPatterns' => [
                        //'GET count' => 'count',
                       ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>'
                    ],
                ],

                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/raca',           //todo:: A funcionar
                    'extraPatterns' => [
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>'
                    ],
                ],

                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/porte',            //todo:: A funcionar
                    'extraPatterns' => [
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>'
                    ]
                ],

                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/associacoes',    //todo:: o get funciona com todos e o post/put/delete funciona só com admin
                    'extraPatterns' => [
                        'GET associacoes' => 'associacoes',         //(ex: api/associacoes)  //todo:: A funcionar
                        'POST associacoes' => 'postassociacoes',    //(ex: api/associacoes) //todo:: A funcionar
                        'PUT {id}' => 'putassociacoes',      //(ex: api/associacoes/{id})   //todo::A funcionar
                        'DELETE {nomeassociacao}' => 'delassociacoes',  //(ex: api/associacoes/{nomeassociacoes}) //todo::A funcionar

                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                        '{nomeassociacao}' => '<nomeassociacao:\\w+>',
                    ]
                ],

                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/ficha-clinica',                //todo:: A funcionar tudo
                    'pluralize' => false,
                    'extraPatterns' => [
                        'GET vacinacao' => 'vacinacao',                                                        //Lista da ficha-clinica das vacinacoes
                        'GET desparasitacao' => 'desparasitacao',                                             //Lista da ficha-clinica da desparasitacao
                        'GET esterilizacao' => 'esterilizacao',                                               //Lista de ficha-clinica da Esterilizacao
                        'GET animal/{animal_id}' => 'por-animal',                                             //Lista da ficha-clinica dos animais (ex: ficha-clinica/animal/1)
                        'POST fichaclinica' => 'postfichaclinica',                                           //Criar ficha-clinica  (ex:api/ficha-clinica/fichaclinica)
                        'DELETE deletefichaclinica/fichaclinica/{fichaclinica}' => 'deletefichaclinica',     //Remover ficha-clinica (ex:ficha-clinica/deletefichaclinica/fichaclinica/1)
                        'PUT putfichaclinica/fichaclinica/{fichaclinica}' => 'putfichaclinica',              //Atualizar ficha-clinica (ex:ficha-clinica/putfichaclinica/fichaclinica/2)
                    ],
                    'tokens' => [
                         '{id}' => '<id:\\d+>',
                         '{animal_id}' => '<animal_id:\\d+>',
                         '{fichaclinica}' => '<fichaclinica:\\d+>',
                    ],

                ],

                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/perfil',               //todo:: A funcionar tudo
                    'pluralize' => false,
                    'extraPatterns' => [
                        'GET user/{user_id}' => 'por-user',                                 //Lista de perfil (ex: api/perfil/user/1)
                        'POST postperfil' => 'postperfil',                                  //Criar perfil (ex:api/perfil/postperfil)
                        'PUT putperfil/perfil/{perfil}' => 'putperfil',                     //Atualizar perfil (ex: api/perfil/putperfil/1)
                        'DELETE deleteperfil/perfil/{perfil}' => 'deleteperfil'             //Remover Perfil (ex:api/perfil/deleteperfil/perfil/1)
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                        '{user_id}' => '<user_id:\\d+>',
                        '{perfil}' => '<perfil:\\d+>'
                    ],

                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/notificacoes',         //todo::A funicionar tudo
                    'pluralize' => false,
                    'extraPatterns' => [

                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                        '{notificaoes}' => '<notificacoes:\\d+>'
                    ]
                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/descontos',                //todo::A funicionar tudo,só o admin que consegue mecher
                    'extraPatterns' => [
                        'POST desconto' => 'postdesconto',              //Criar desconto (ex:api/descontos)
                        'PUT {id}' => 'putdesconto',                    //Atualizar desconto (ex:api/descontos/1)
                        'DELETE {id}' => 'deletedesconto',              //Deletar desconto (ex:api/descontos/1)
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                        '{desconto}' => '<desconto:\\w+>'
                        ]
                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/favoritos',            //todo::A funicionar tudo
                    'extraPatterns' => [
                        'GET' => 'getfavoritos',                        //Lista de favoritos (ex:api/favoritos)
                        'POST {id}' => 'postfavorito',                  //Criar desconto (ex:api/favoritos/12)
                        'DELETE {id}' => 'deletefavorito',              //Deletar desconto (ex:api/descontos/12)
                    ],
                    'tokens' => [
                        '{id}' => '<id:\\d+>',
                    ]
                ],
                [
                    'class' => 'yii\rest\UrlRule',
                    'controller' => 'api/fotografia',
                    'extraPatterns' => [

                    ]
                ],

            ],
        ],
    ],


    'params' => $params,
];
