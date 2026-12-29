(ns clojurelings.functions3
  (:require [clojure.test :refer [deftest is]]))

;; Functions can have multiple arities (great for default arguments!)
;; and variadic parameter lists using `& rest`.

;; TODO: Implement multi-arity `greet`:
;; - 0 args: returns "Hello, world!"
;; - 1 arg `[name]`: returns "Hello, <name>!"
;; - 2 args `[greeting name]`: returns "<greeting>, <name>!"
(defn greet
  ___)

;; TODO: Implement variadic `average` taking 1 or more numbers `[first-n & more]`
;; and returning their exact average.
(defn average [first-n & more]
  ___)

;; Don't change the tests below!
(deftest arity-and-variadic-test
  (is (= "Hello, world!" (greet)))
  (is (= "Hello, Rich!" (greet "Rich")))
  (is (= "Oi, Ada!" (greet "Oi" "Ada")))
  (is (= 10 (average 10)))
  (is (= 5 (average 2 4 6 8)))
  (is (= 5/2 (average 2 3))))
