create table activos_tecnologicos (costo_adquisicion decimal(12,2) not null, fecha_ingreso datetime(6) not null, id_categoria bigint not null, id_activo uuid not null, folio_inventario varchar(50) not null, numero_serie varchar(100) not null, marca_modelo varchar(255) not null, estado enum ('ASIGNADO','BAJA','DISPONIBLE','EN_MANTENIMIENTO') not null, primary key (id_activo)) engine=InnoDB;
create table categorias (id_categoria bigint not null auto_increment, codigo_prefijo varchar(10) not null, nombre_categoria varchar(100) not null, primary key (id_categoria)) engine=InnoDB;
alter table if exists activos_tecnologicos add constraint UKjej2s0e1h347yl084p6hnv1q7 unique (folio_inventario);
alter table if exists activos_tecnologicos add constraint UK9c6flh5nc5qaxj4l7jxc0qe89 unique (numero_serie);
alter table if exists categorias add constraint UKrq458cn2va8vm93y3ancqybwa unique (codigo_prefijo);
alter table if exists activos_tecnologicos add constraint FKanvft9iahaakudfolx9ohghwu foreign key (id_categoria) references categorias (id_categoria);
