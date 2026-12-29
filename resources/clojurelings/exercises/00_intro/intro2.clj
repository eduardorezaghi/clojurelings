(ns clojurelings.intro2
  (:require [clojure.test :refer [deftest is]]))

;; TODO: Fix the code below so it prints "Hello, Clojure!" to stdout.
(defn -main []
  (printline "Hello, Clojure!"))

;; Don't change the tests below!
(deftest prints-hello
  (is (= "Hello, Clojure!\n" (with-out-str (-main)))))
