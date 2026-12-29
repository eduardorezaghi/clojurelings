(ns clojurelings.intro2
  (:require [clojure.test :refer [deftest is]]))

(defn -main []
  (println "Hello, Clojure!"))

(deftest prints-hello
  (is (= "Hello, Clojure!\n" (with-out-str (-main)))))
