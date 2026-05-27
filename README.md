# SmartSlot : Parking made simple

## brief description


O projeto **SmartSlot** consiste no desenvolvimento de uma **plataforma web para a gestão de estacionamentos privados**, destinada tanto a gestores de parques como a clientes. A solução pretende resolver problemas como a falta de informação em tempo real sobre lugares disponíveis, a dificuldade em controlar lugares reservados ou de acesso exclusivo e a ausência de dados históricos que apoiem decisões estratégicas.

A plataforma disponibiliza as seguintes funcionalidades:

* Configuração e gestão de parques, pisos, secções e lugares de estacionamento;
* Monitorização em tempo real da ocupação dos lugares;
* Registo e controlo de entradas e saídas;
* Consulta de dados estatísticos e históricos sobre a utilização do estacionamento;
* Gestão de clientes com acesso exclusivo;
* Subscrição de lugares exclusivos por parte dos clientes;
* Identificação de situações de estacionamento indevido;
* Geração de alertas associados a infrações ou estacionamento abusivo.

Desta forma, o **SmartSlot** garante uma gestão mais organizada, eficiente e otimizada dos estacionamentos privados.



## Project Team


| Role | Name | Number |
|------|------|--------|
| Team Manager | Gonçalo Figueiredo | 125990 |
| Product Owner | João Ribeiro | 119625 |
| Architect | Bernardo Santos | 125962 |
| DevOps master | Cristiane Moreno | 128076 |


## Arquitetura

![Arquitetura](reports/project_architecture.svg)
| Camada | Tecnologia |
|--------|------------|
| Data Source | Python (simulação de sensores) |
| Message Broker | RabbitMQ |
| Database | PostgreSQL + TimescaleDB |
| Backend | Spring Boot |
| Frontend | React + Vite |



## Bookmarks

[Protótipo Figma](https://www.figma.com/design/cMAvbOlztmG9y9bcSX3X79/Projeto-IES?node-id=0-1&t=tXoLkR2t5Wr3rxo7-1)

