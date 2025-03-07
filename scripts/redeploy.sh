#!/bin/bash

# first terminate any old ones
docker kill ece651_SF_ci
docker rm ece651_SF_ci

# now run the new one
docker run -d --name ece651_SF_ci -p 1651:1651 -t citest ./gradlew run

