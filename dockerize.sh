#!/bin/bash 

if [ -z "$VERSION" ]; then 
    VERSION='latest'
fi

docker build --no-cache -t lanphgphm/service-auth:"$VERSION" .

docker push lanphgphm/service-auth:"$VERSION"