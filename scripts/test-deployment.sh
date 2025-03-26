#!/bin/bash

#annoying thing about docker:
#hard to tell when service inside it is actually up and running..
#have to just try to connect.
# Wait for the service to be up and running
sleep 10

# Check the logs of the Docker container for "Hello World!"
#if docker logs ece651_SF_CD | grep -q "Hello World!"; then
#  echo "Test passed: 'Hello World!' found in logs."
#  exit 0
#else
#  echo "Test failed: 'Hello World!' not found in logs."
#  exit 1
#fi