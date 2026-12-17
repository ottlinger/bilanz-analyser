# Agentic instructions

## Application layout

* The app is a spring-boot-backed frontend and backend application.
* You can upload an ODS file with a specific structure and perform analyses on this data.

### Application information

* Subfolder docs contains the generated Maven site of the project and shall not be touched/scanned.

### Java application

* Run tests.
* Runs Spring boot via mvnw spring-boot:run
* Backend needs a special-crafted OpenOffice Calc file.
* This file is uploaded and can be analysed afterwards.
* All data of an uploaded file will be loaded into the database.
* Frontend activities/filtering work on this data.

## Code style

* Do not use star imports.
* Use assertJ assertions.
* Write tests in jUnit.

## References

* Consider issues at https://github.com/ottlinger/bilanz-analyser/issues
* Make sure all tests pass.
* 
