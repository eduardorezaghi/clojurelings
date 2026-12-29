(ns clojurelings.spec1
  (:require [clojure.spec.alpha :as s]
            [clojure.test :refer [deftest is]]))

(s/def ::pos-even (s/and int? pos? even?))
(s/def ::id (s/or :num int? :str string?))
(s/def ::tags (s/coll-of keyword? :kind vector? :min-count 1))

(deftest spec-basics-test
  (is (s/valid? ::pos-even 4))
  (is (not (s/valid? ::pos-even -4)))
  (is (not (s/valid? ::pos-even 3)))
  (is (= [:num 42] (s/conform ::id 42)))
  (is (= [:str "abc"] (s/conform ::id "abc")))
  (is (= ::s/invalid (s/conform ::id :kw)))
  (is (s/valid? ::tags [:clojure :lisp]))
  (is (not (s/valid? ::tags [])))
  (is (not (s/valid? ::tags '(:clojure)))))
