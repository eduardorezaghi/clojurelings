(ns clojurelings.conditionals2
  (:require [clojure.test :refer [deftest is]]))

(defn fizzbuzz [n]
  (cond
    (zero? (mod n 15)) "FizzBuzz"
    (zero? (mod n 3))  "Fizz"
    (zero? (mod n 5))  "Buzz"
    :else              n))

(defn http-status [code]
  (case code
    200 :ok
    201 :created
    404 :not-found
    500 :server-error
    :unknown))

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
