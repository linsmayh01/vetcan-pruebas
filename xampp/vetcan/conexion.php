<?php
// Conexión a MySQL de XAMPP (usuario root sin contraseña)
$conexion = new mysqli('localhost', 'root', '', 'vetcan');
if ($conexion->connect_error) {
    die('No se pudo conectar a la base de datos: ' . $conexion->connect_error);
}
$conexion->set_charset('utf8mb4');
// Las páginas de la API (carpeta api) definen SIN_SESION para no bloquearse entre ellas
if (!defined('SIN_SESION')) { session_start(); }

function e($texto) { return htmlspecialchars((string)$texto, ENT_QUOTES, 'UTF-8'); }
