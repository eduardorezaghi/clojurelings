(ns clojurelings.recursion1
  (:require [clojure.test :refer [deftest is]]))

;; The JVM does not optimize general tail calls, so Clojure provides `loop`/`recur`
;; for constant-stack-space recursion. `recur` MUST be in tail position.

;; TODO: Rewrite `sum-up-to` using `loop`/`recur` so `(sum-up-to 100000)` does
;; not blow the stack!
(defn sum-up-to [n]
  (if (<= n 0)
    0
    (+ n (sum-up-to (dec n)))))

;; TODO: Implement `(factorial n)` using `loop`/`recur` and `*'`.
(defn factorial [n]
  ___)

;; Don't change the tests below!
(deftest loop-recur-test
  (is (= 0 (sum-up-to 0)))
  (is (= 55 (sum-up-to 10)))
  (is (= 5000050000 (sum-up-to 100000)))
  (is (= 1 (factorial 0)))
  (is (= 120 (factorial 5)))
  (is (= 2432902008176640000N (factorial 20))))
