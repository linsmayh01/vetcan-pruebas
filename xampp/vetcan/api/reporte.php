<?php
// Genera el reporte. Tarda 2 s a propósito (para practicar esperas).
define('SIN_SESION', true);
require __DIR__ . '/../conexion.php';
header('Content-Type: application/json; charset=utf-8');
sleep(2);
$total = (int)$conexion->query('SELECT COUNT(*) FROM pacientes')->fetch_row()[0];
echo json_encode(['mensaje' => 'Reporte listo', 'total' => $total], JSON_UNESCAPED_UNICODE);
