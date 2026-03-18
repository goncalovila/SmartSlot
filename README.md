# SmartSlot : Parking made simple

## brief description


O projeto consiste no **desenvolvimento de uma plataforma web para a gestão de estacionamentos privados** (ex: shoppings, centros comerciais, empresas), destinada tanto a clientes do estacionamento como aos respetivos gestores, com monitorização em tempo real da ocupação, entradas, saídas e infrações, garantindo controlo total e otimização do mesmo. A plataforma disponibilizará as seguintes funcionalidades:

- Disponibilização de dados estatísticos sobre a utilização do estacionamento, com base em registos históricos, permitindo analisar padrões de ocupação e apoiar a tomada de decisão;

- Fazer registo e gestão de clientes com acesso exclusivo;

- Visualização em tempo real do estado de cada lugar de estacionamento, possibilitando uma monitorização contínua da disponibilidade;

- Geração de alertas associados a situações de estacionamento abusivo.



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
| Message Broker | MQTT mosquitto |
| Database | PostgreSQL |
| Backend | Spring Boot |
| Frontend | React + Vite |



## Bookmarks

[Protótipo Figma](https://www.figma.com/design/cMAvbOlztmG9y9bcSX3X79/Projeto-IES?node-id=0-1&t=tXoLkR2t5Wr3rxo7-1)

