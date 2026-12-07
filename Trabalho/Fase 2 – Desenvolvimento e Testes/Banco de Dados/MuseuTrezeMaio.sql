create database MuseuTrezeMaio;
use MuseuTrezeMaio;

create table usuarios (
	id int auto_increment primary key,
    nome varchar(100) not null,
    email varchar (100) not null unique,
    senha varchar(100) not null,
    acesso varchar(100) not null,
    situacao_usuario boolean not null,
    data_cadastro date not null
);

create table categorias (
	id int auto_increment primary key,
    nome varchar (50) not null unique,
    descricao varchar(255)
);

create table noticias (
	id int auto_increment primary key,
    titulo varchar(100) not null,
    resumo varchar(255) not null,
    texto text not null,
    capa varchar(255),
    categoria_id int not null,
    usuario_id int not null,
    autor varchar(100) not null,
    data_publicacao date not null,
    situacao_noticia varchar(20) not null,
    destaque boolean not null,
    constraint fk_noticia_categoria foreign key (categoria_id) references categorias(id),
    constraint fk_noticia_usuario foreign key (usuario_id) references usuarios(id)
);
