<?php
// Resumen de pacientes por estado. Tarda 1.5 s a propósito (para practicar esperas).
define('SIN_SESION', true);
require __DIR__ . '/../conexion.php';
header('Content-Type: application/json; charset=utf-8');
usleep(1500000);

$cuenta = ['En espera' => 0, 'En consulta' => 0, 'Atendido' => 0];
$res = $conexion->query('SELECT estado, COUNT(*) AS n FROM pacientes GROUP BY estado');
while ($fila = $res->fetch_assoc()) {
    $cuenta[$fila['estado']] = (int)$fila['n'];
}
$total = array_sum($cuenta);
echo json_encode([
    'total' => $total,
    'en espera' => $cuenta['En espera'],
    'en_proceso' => $cuenta['En consulta'],
    'atendidos' => $cuenta['Atendido'],
    'texto' => 'Resumen cargado: ' . $total . ' pacientes (' . $cuenta['En espera'] . ' en espera, '
        . $cuenta['En consulta'] . ' en consulta, ' . $cuenta['Atendido'] . ' atendidos)',
], JSON_UNESCAPED_UNICODE);
