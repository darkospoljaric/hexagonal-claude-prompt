This is a hexagonal architecture styled project. 

The folder structure in the main package in src/main/java is the following
/app
/app/service
/app/port/driving
/app/port/driven
/adapter
/adapter/driving
/adapter/driven
/config
/domain

Every use case should be represented as an interface in the /app/port/driving folder.
Use case implementations should be in the /app/service folder.

Make sure, at all costs, not to leak any framework or library classes details into the port and service folders.