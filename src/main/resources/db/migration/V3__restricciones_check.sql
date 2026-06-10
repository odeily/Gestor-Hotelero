ALTER TABLE CLIENTE ADD CONSTRAINT chk_cliente_sexo CHECK (sexo IN ('F', 'M'));
ALTER TABLE RECEPCIONISTA ADD CONSTRAINT chk_recep_sueldo CHECK (sueldo_anual > 0);
ALTER TABLE LIMPIADOR ADD CONSTRAINT chk_limp_sueldo CHECK (sueldo_anual > 0);
ALTER TABLE ANIMADOR ADD CONSTRAINT chk_anim_sueldo CHECK (sueldo_anual > 0);
ALTER TABLE HABITACION ADD CONSTRAINT chk_hab_precio CHECK (precio > 0);
ALTER TABLE HABITACION ADD CONSTRAINT chk_hab_capacidad CHECK (capacidad > 0);
ALTER TABLE HABITACION ADD CONSTRAINT chk_hab_metros CHECK (metros_cuadrados > 0);
ALTER TABLE INSTALACION ADD CONSTRAINT chk_inst_aforo CHECK (aforo_max > 0);
ALTER TABLE SERVICIOS_HOTEL ADD CONSTRAINT chk_serv_precio CHECK (precio >= 0);
ALTER TABLE RESERVA ADD CONSTRAINT chk_reserva_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio);
ALTER TABLE OFERTA ADD CONSTRAINT chk_oferta_comision CHECK (importe_comision >= 0);

