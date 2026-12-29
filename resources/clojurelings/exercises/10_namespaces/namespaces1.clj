(ns clojurelings.namespaces1
  ;; TODO: Add `:require` clauses for:
  ;; - `clojure.string` aliased as `str`
  ;; - `clojure.set` referring `union` and `intersection`
  (:require [clojure.test :refer [deftest is]]))

(defn slugify [s]
  (-> s str/trim str/lower-case (str/replace #"\s+" "-")))

(defn shared-and-all [a b]
  {:shared (intersection a b)
   :all (union a b)})

;; Don't change the tests below!
(deftest namespaces-require-test
  (is (= "hello-clojure-world" (slugify "  Hello   Clojure World ")))
  (is (= {:shared #{:b} :all #{:a :b :c}}
         (shared-and-all #{:a :b} #{:b :c}))))
