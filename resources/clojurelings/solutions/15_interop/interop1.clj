(ns clojurelings.interop1
  (:require [clojure.test :refer [deftest is]]))

(defn starts-with-java? [s prefix]
  (.startsWith ^String s ^String prefix))

(defn hypotenuse [a b]
  (Math/hypot a b))

(defn build-greeting [a b c]
  (.toString
   (doto (StringBuilder.)
     (.append a)
     (.append b)
     (.append c))))

(deftest java-interop-test
  (is (true? (starts-with-java? "clojure" "clo")))
  (is (false? (starts-with-java? "clojure" "rust")))
  (is (= 5.0 (hypotenuse 3 4)))
  (is (= "Hello, JVM!" (build-greeting "Hello" ", " "JVM!"))))
