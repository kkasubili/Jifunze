<?php
declare(strict_types=1);

// Update these credentials for your local or free PHP/MySQL hosting environment
define('DB_HOST', getenv('MSOMAJI_DB_HOST') ?: 'localhost');
define('DB_NAME', getenv('MSOMAJI_DB_NAME') ?: 'msomaji_db');
define('DB_USER', getenv('MSOMAJI_DB_USER') ?: 'root');
define('DB_PASS', getenv('MSOMAJI_DB_PASS') ?: '');
define('DB_CHARSET', 'utf8mb4');

function getDbConnection(): PDO
{
    static $pdo = null;
    if ($pdo instanceof PDO) {
        return $pdo;
    }

    $dsn = sprintf(
        'mysql:host=%s;dbname=%s;charset=%s',
        DB_HOST,
        DB_NAME,
        DB_CHARSET
    );

    $options = [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ];

    $pdo = new PDO($dsn, DB_USER, DB_PASS, $options);
    return $pdo;
}
