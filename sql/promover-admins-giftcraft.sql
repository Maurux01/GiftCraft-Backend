-- Promueve a ADMIN solo a las cuatro cuentas incluidas en la whitelist.
-- Ejecutar una sola vez sobre la base de datos existente:
--   psql "$DB_URL" -f sql/promover-admins-giftcraft.sql
--
-- Después de ejecutarlo, los usuarios afectados deben iniciar sesión de nuevo
-- para recibir un JWT con el rol ADMIN actualizado.

UPDATE usuarios
SET rol = 'ADMIN'
WHERE lower(correo) IN (
    'mauro@giftcraft.com',
    'alexandra@giftcraft.com',
    'leidy@giftcraft.com',
    'nataliavillalobos@giftcraft.com'
);
