# Error no se guarda en bbdd
Spring Data R2DBC decide si hacer INSERT o UPDATE basándose en si el @Id es null o no. Como tu id ya viene informado desde el comando (123e4567-e89b-12d3-a456-426614174000), R2DBC asume que el registro ya existe e intenta actualizarlo — como no existe, el UPDATE afecta 0 filas y no guarda nada.

