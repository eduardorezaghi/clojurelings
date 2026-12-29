(ns clojurelings.functions1
  (:require [clojure.test :refer [deftest is]]))

;; TODO: Define a zero-argument function named `call-me` that returns `:called`.

;; Don't change the tests below!
(deftest call-me-test
  (is (= :called (call-me))))
