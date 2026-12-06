#!/bin/bash
mkdir -p out
javac -d out src/secm/*.java && java -cp out secm.MainApp
