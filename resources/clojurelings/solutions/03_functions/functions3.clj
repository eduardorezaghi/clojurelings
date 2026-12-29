(ns clojurelings.functions3
  (:require [clojure.test :refer [deftest is]]))

(defn greet
  ([] (greet "Hello" "world"))
  ([name] (greet "Hello" name))
  ([greeting name] (str greeting ", " name "!")))

(defn average [first-n & more]
  (let [nums (cons first-n more)]
    (/ (apply + nums) (count nums))))

(deftest arity-and-variadic-test
  (is (= "Hello, world!" (greet)))
  (is (= "Hello, Rich!" (greet "Rich")))
  (is (= "Oi, Ada!" (greet "Oi" "Ada")))
  (is (= 10 (average 10)))
  (is (= 5 (average 2 4 6 8)))
  (is (= 5/2 (average 2 3))))
