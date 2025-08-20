Build:
docker run --rm -v %cd%:/src -w /src maven:3.9.11-eclipse-temurin-21 mvn -q -DskipTests package
Run:
java -jar target/fhir-rdf-cli-1.0.0-jar-with-dependencies.jar -i test_data/RXX_EZPRAVA_6922AB69EC6A4ED1BC8A560D662B4588_fhir.xml -o test_data/RXX_EZPRAVA_6922AB69EC6A4ED1BC8A560D662B4588_fhir.ttl -fhir r5 -pretty