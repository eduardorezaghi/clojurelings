(ns clojurelings.functions1
  (:require [clojure.test :refer [deftest is]]))

(defn call-me []
  :called)

(deftest call-me-test
  (is (= :called (call-me))))
