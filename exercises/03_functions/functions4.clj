(ns clojurelings.functions4
  (:require [clojure.test :refer [deftest is]]))

;; Functions are first-class values: you can create anonymous functions with
;; `(fn [x] ...)` or the shorthand `#(... % ...)`, pass functions as arguments,
;; and return closures from functions.

;; TODO: Return a function that adds `n` to its argument.
(defn make-adder [n]
  ___)

;; TODO: Apply function `f` twice to `x`: `(f (f x))`.
(defn apply-twice [f x]
  ___)

;; TODO: Use anonymous function shorthand `#(...)` to double each number.
(def doubled (map ___ [1 2 3 4]))

;; Don't change the tests below!
(deftest higher-order-test
  (let [add-5 (make-adder 5)]
    (is (= 12 (add-5 7)))
    (is (= 5 (add-5 0))))
  (is (= 12 (apply-twice #(* % 2) 3)))
  (is (= "!!!" (apply-twice #(str % "!") "!")))
  (is (= [2 4 6 8] (vec doubled))))
