(ns clojurelings.conditionals2
  (:require [clojure.test :refer [deftest is]]))

;; `cond` checks condition/expression pairs top-to-bottom (`:else` as default).
;; `case` dispatches on compile-time constants in O(1) time.

;; TODO: Implement `fizzbuzz` using `cond`:
;; - divisible by 15 -> "FizzBuzz"
;; - divisible by 3  -> "Fizz"
;; - divisible by 5  -> "Buzz"
;; - otherwise       -> n
(defn fizzbuzz [n]
  ___)

;; TODO: Implement `http-status` using `case`:
;; 200 -> :ok, 201 -> :created, 404 -> :not-found, 500 -> :server-error,
;; anything else -> :unknown.
(defn http-status [code]
  ___)

;; Don't change the tests below!
(deftest cond-and-case-test
  (is (= "FizzBuzz" (fizzbuzz 15)))
  (is (= "Fizz" (fizzbuzz 9)))
  (is (= "Buzz" (fizzbuzz 10)))
  (is (= 7 (fizzbuzz 7)))
  (is (= :ok (http-status 200)))
  (is (= :created (http-status 201)))
  (is (= :not-found (http-status 404)))
  (is (= :server-error (http-status 500)))
  (is (= :unknown (http-status 418))))
