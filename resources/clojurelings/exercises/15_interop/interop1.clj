(ns clojurelings.interop1
  (:require [clojure.test :refer [deftest is]]))

;; Clojure hosts directly on the JVM with crisp Java interop syntax:
;; - Instance method: `(.method obj arg1)`
;; - Static method:   `(ClassName/staticMethod arg1)`
;; - Constructor:     `(ClassName. arg1)`
;; - Mutating chain:  `(doto (StringBuilder.) (.append "a") (.append "b"))`

;; TODO: Return true if string `s` starts with `prefix` using `.startsWith`.
(defn starts-with-java? [s prefix]
  ___)

;; TODO: Return the hypotenuse `sqrt(a^2 + b^2)` using `Math/hypot`.
(defn hypotenuse [a b]
  ___)

;; TODO: Build a string by appending all `parts` into a `(StringBuilder.)` using `doto`
;; and calling `.toString`.
(defn build-greeting [a b c]
  ___)

;; Don't change the tests below!
(deftest java-interop-test
  (is (true? (starts-with-java? "clojure" "clo")))
  (is (false? (starts-with-java? "clojure" "rust")))
  (is (= 5.0 (hypotenuse 3 4)))
  (is (= "Hello, JVM!" (build-greeting "Hello" ", " "JVM!"))))
